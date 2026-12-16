BEGIN;
LOCK TABLE roles, employees IN ACCESS EXCLUSIVE MODE;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS owner boolean NOT NULL DEFAULT false;
INSERT INTO roles (name, description)
VALUES
    ('MANAGER', 'Gerente'),
    ('SALESPERSON', 'Vendedor'),
    ('STOCK', 'Estoquista'),
    ('BUYER', 'Comprador'),
    ('FINANCIAL', 'Financeiro')
ON CONFLICT (name) DO NOTHING;

DO $migration$
DECLARE
    chosen integer := nullif(current_setting('erp.owner_id', true), '')::integer;
    existing integer;
BEGIN
    IF (SELECT count(*) FROM employees WHERE owner) > 1 THEN
        RAISE EXCEPTION 'Multiple existing owners';
    END IF;
    SELECT id INTO existing FROM employees WHERE owner;
    IF existing IS NOT NULL AND chosen IS NOT NULL AND chosen <> existing THEN
        RAISE EXCEPTION 'Cannot replace existing owner';
    END IF;
    chosen := coalesce(existing, chosen);
    IF NOT EXISTS (SELECT 1 FROM employees e JOIN roles r ON r.id = e.role_id
                   WHERE e.id = chosen AND e.status AND upper(trim(r.name)) IN ('MANAGER','ADMIN')) THEN
        RAISE EXCEPTION 'Set erp.owner_id to a verified active ADMIN or MANAGER';
    END IF;
    UPDATE employees SET role_id = (SELECT id FROM roles WHERE name = 'MANAGER'),
        owner = (id = chosen), updated_at = CURRENT_TIMESTAMP
    WHERE id = chosen OR role_id IN (SELECT id FROM roles WHERE upper(trim(name)) = 'ADMIN');
    DELETE FROM roles WHERE upper(trim(name)) = 'ADMIN';
END
$migration$;

CREATE UNIQUE INDEX IF NOT EXISTS uk_employees_single_owner ON employees(owner) WHERE owner;
COMMIT;
