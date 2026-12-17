"""Disposable HTTP integration checks for the ERP API. Requires Python 3.10+ and Compose v2.24.4+."""
import json
import os
from concurrent.futures import ThreadPoolExecutor
from contextlib import contextmanager
from pathlib import Path
import secrets
import subprocess
import tempfile
import time
import urllib.error
import urllib.request


ROOT = Path(__file__).resolve().parents[1]


def check(condition, message):
    if not condition:
        raise AssertionError(message)


def run(args, stdin="", timeout=90, show=False):
    result = subprocess.run(args, cwd=ROOT, input=stdin.encode("utf-8"), timeout=timeout,
                            stdout=None if show else subprocess.PIPE, check=True)
    return result.stdout.decode("utf-8").strip() if result.stdout else ""


@contextmanager
def installation():
    project = "erpcheck" + secrets.token_hex(8)
    print("Disposable project:", project, flush=True)
    label = "label=com.docker.compose.project=" + project
    for command in (["ps", "-a"], ["volume", "ls"], ["network", "ls"]):
        check(not run(["docker", *command, "-q", "--filter", label]), "Project already exists")
    with tempfile.TemporaryDirectory() as tmp:
        override = Path(tmp) / "isolation.yml"
        override.write_text(f"""services:
  postgres:
    container_name: {project}-db
  backend:
    container_name: {project}-api
    ports: !override
      - "127.0.0.1::8080"
""", encoding="utf-8")
        empty = Path(tmp) / "empty.env"
        empty.touch()
        compose = ["docker", "compose", "--env-file", str(empty), "-p", project,
                   "-f", "docker-compose.yml", "-f", str(override)]
        os.environ.update(JWT_SECRET=secrets.token_hex(48),
                          SPRING_DATASOURCE_PASSWORD=secrets.token_hex(32))
        config = json.loads(run([*compose, "config", "--format", "json"]))
        volume = config["volumes"]["postgres_data"]
        check(volume["name"] == project + "_postgres_data" and not volume.get("external"),
              "Expected a project-scoped database volume")
        check(not run(["docker", "volume", "ls", "-q", "--filter", "name=" + volume["name"]]),
              "Refusing to use an existing volume")
        try:
            run([*compose, "up", "-d", "--build", "--wait", "--wait-timeout", "150"],
                timeout=900, show=True)
            address = run([*compose, "port", "backend", "8080"])
            check(address.startswith("127.0.0.1:"), "API must only listen on loopback")
            yield "http://" + address, ["docker", "exec", "-i", project + "-db",
                                        "psql", "-XqAt", "-v", "ON_ERROR_STOP=1",
                                        "-U", "postgres", "-d", "system_erp"]
        finally:
            run([*compose, "down", "--volumes"], timeout=180, show=True)
            image = project + "-backend:latest"
            if run(["docker", "image", "ls", "-q", "--filter", label, image]):
                run(["docker", "image", "rm", image])


class Api:
    def __init__(self, url):
        self.url = url
        self.token = None

    def call(self, path, body=None, method=None, expected=(200, 201, 204)):
        headers = {"Content-Type": "application/json"}
        if self.token:
            headers["Authorization"] = "Bearer " + self.token
        data = json.dumps(body).encode() if body is not None else None
        request = urllib.request.Request(self.url + "/" + path, data, headers, method=method)
        try:
            response = urllib.request.urlopen(request, timeout=35)
        except urllib.error.HTTPError as error:
            response = error
        with response:
            check(response.status in expected, f"{request.get_method()} /{path} returned {response.status}")
            return json.loads(response.read() or b"{}")


def bootstrap(api, psql):
    check(run(psql, "SHOW server_version_num;").startswith("17"), "Expected PostgreSQL 17")
    check(run(psql, "SELECT count(*) FROM employees;") == "0", "Expected empty database")
    password = secrets.token_hex(16)
    # Generate a synthetic BCrypt hash without persisting the extension.
    digest = run(psql, "BEGIN; CREATE EXTENSION pgcrypto; SELECT crypt('" + password
                 + "', gen_salt('bf', 10)); ROLLBACK;")
    run([*psql, "-f", "/bootstrap.sql"], "Test Owner\n01122233344\nowner@erp.test\n" + digest + "\n")
    for _ in range(90):
        try:
            if api.call("actuator/health")["status"] == "UP":
                break
        except (urllib.error.URLError, ConnectionError):
            pass
        time.sleep(1)
    else:
        raise RuntimeError("API did not become healthy")
    login = api.call("auth/login", {"email": "owner@erp.test", "password": password})
    check(login["owner"], "Expected the bootstrap owner")
    api.token = login["access_token"]
    print("PostgreSQL 17, schema, owner and login OK", flush=True)


def catalog(api):
    category = api.call("categories", dict(name="Test", status=True))["id"]
    supplier = api.call("suppliers", dict(
        name="Synthetic", legalName="Synthetic", tradeName="Synthetic", cnpj="12345678000195",
        contactName="Test", email="supplier@erp.test", phone="11999999999", zipCode="01001000",
        street="Test", number="1", district="Test", city="Test", state="SP", status=True))["id"]
    client = api.call("clients", dict(name="Test", clientType="PF", cpfCnpj="12345678909",
                                      phone="11999999999", email="client@erp.test", status=True))["id"]
    product = dict(name="Part", brand="Test", categoryId=category, supplierId=supplier,
                   partNumber="T01", salePrice=10, unit="UN", status=True)
    product_id = api.call("products", dict(product, costPrice=4))["id"]
    stock_id = api.call("stock", dict(productId=product_id, quantity=2, minQuantity=1))["id"]
    staff = Api(api.url)
    password = secrets.token_hex(16)
    api.call("employees", dict(name="Stock", cpf="55555555555", email="stock@erp.test",
                               password=password, roleName="STOCK", status=True))
    staff.token = staff.call("auth/login", dict(email="stock@erp.test", password=password))["access_token"]
    path = f"products/{product_id}"
    updated = staff.call(path, dict(product, name="Updated"), "PUT")
    check(updated.get("costPrice") is None and updated["name"] == "Updated", "Stock edit failed")
    check(api.call(path)["costPrice"] == 4, "Operational edit changed cost")
    print("Catalog, opening balance and role-based cost handling OK", flush=True)
    return product_id, stock_id, supplier, client


def race(api, psql, paths, stock_id):
    # Hold the stock row until both HTTP transactions are blocked inside PostgreSQL.
    with ThreadPoolExecutor(max_workers=2) as pool:
        with subprocess.Popen(psql, stdin=subprocess.PIPE, stdout=subprocess.PIPE) as lock:
            try:
                lock.stdin.write(f"BEGIN; SELECT id FROM stock WHERE id={int(stock_id)} FOR UPDATE;\n".encode())
                lock.stdin.flush()
                check(pool.submit(lock.stdout.readline).result(timeout=10).decode().strip() == str(stock_id), "Stock lock failed")
                calls = [pool.submit(api.call, path, None, "PATCH", (200, 400)) for path in paths]
                deadline = time.monotonic() + 15
                while time.monotonic() < deadline:
                    waiting = run(psql, "SELECT count(*) FROM pg_stat_activity WHERE datname=current_database() "
                                  "AND state='active' AND wait_event_type='Lock';", timeout=10)
                    if int(waiting) >= 2:
                        break
                    time.sleep(0.1)
                else:
                    raise AssertionError("Did not observe two concurrent PostgreSQL transactions")
            finally:
                lock.communicate(b"ROLLBACK;\n", timeout=10)
        return [call.result() for call in calls]


def transactions(api, psql, product, stock, supplier, client):
    purchase = dict(supplierId=supplier, items=[dict(productId=product, quantity=8, unitCost=4)])
    sale = dict(clientId=client, items=[dict(productId=product, quantity=7)],
                payments=[dict(paymentMethodId=api.call("payment-methods")[0]["id"], amount=70)])
    for route, body in (("sales", sale), ("purchases", purchase)):
        draft = api.call(route, body)["id"]
        cancelled = api.call(f"{route}/cancel/{draft}", method="PATCH")
        check(cancelled["status"] == "CANCELADA", "Pending cancellation failed")

    receipt = api.call("purchases", purchase)
    check(receipt["total"] == 32, "Incorrect purchase total")
    pid = receipt["id"]
    results = race(api, psql, [f"purchases/confirm/{pid}"] * 2, stock)
    check({r["status"] for r in results} == {"RECEBIDA", 400}, "Duplicate receipt")
    check(api.call(f"stock/{stock}")["quantity"] == 10, "Expected one receipt")
    check(api.call(f"purchases/{pid}", method="DELETE")["action"] == "DEACTIVATED", "Lost history")

    sales = [api.call("sales", sale)["id"] for _ in range(2)]
    results = race(api, psql, [f"sales/finalize/{i}" for i in sales], stock)
    check({r["status"] for r in results} == {"FINALIZADA", 400}, "Overselling")
    states = {api.call(f"sales/{i}")["status"] for i in sales}
    check(states == {"FINALIZADA", "PENDENTE"}, "Incorrect sale state after rollback")
    check(api.call(f"stock/{stock}")["quantity"] == 3, "Incorrect closing balance")
    history = sorted(api.call(f"stock/movements/{product}"), key=lambda row: row["id"])
    check([(m["previousBalance"], m["currentBalance"]) for m in history] == [(0, 2), (2, 10), (10, 3)],
          "Balance and history diverged")
    check(history[1]["purchaseId"] == pid, "Missing purchase reference")
    print("Concurrent receipt and sales OK. Balances 0 -> 2 -> 10 -> 3", flush=True)


if __name__ == "__main__":
    with installation() as (address, database):
        api = Api(address)
        bootstrap(api, database)
        transactions(api, database, *catalog(api))
