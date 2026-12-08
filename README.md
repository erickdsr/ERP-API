# GarageOS Backend

API REST para gestão de distribuidoras e oficinas automotivas. Este repositório contém somente o backend Java; qualquer aplicação cliente pode consumir a API separadamente.

## Tecnologias

- Java 21 e Spring Boot;
- Spring Web, Security, OAuth2 Resource Server, Data JPA e Bean Validation;
- PostgreSQL 17;
- JWT e BCrypt;
- Spring Boot Actuator;
- Swagger/OpenAPI e Maven.

## Funcionalidades

- Autenticação JWT e autorização por perfis;
- clientes, funcionários e fornecedores;
- categorias, produtos e estoque;
- compras, vendas e formas de pagamento;
- movimentações e regras de exclusão segura;
- documentação interativa e endpoint de saúde da API.

Os módulos Java estão organizados por domínio em `../src/main/java/com/distribuidora/system_oficina`.

## Configuração local

Copie `../data/.env.example` para `../data/.env` e defina valores seguros para `JWT_SECRET` e `ADMIN_PASSWORD`.

Inicie o PostgreSQL pelo Docker Compose:

```powershell
docker compose --env-file data/.env -f data/docker-compose.yml up -d postgres
```

Para executar a API localmente, configure no terminal as variáveis de banco e JWT listadas abaixo e execute na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

A API fica disponível em `http://localhost:8080`. O Swagger fica em `http://localhost:8080/swagger-ui/index.html`, e a saúde da aplicação em `http://localhost:8080/actuator/health`.

## Executar tudo com Docker Compose

```powershell
docker compose --env-file data/.env -f data/docker-compose.yml up --build
```

Isso inicia a API e o PostgreSQL. O banco usa o volume persistente `postgres_data`.

## Variáveis de ambiente

| Variável | Uso |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco |
| `JWT_SECRET` | Chave usada para assinar tokens JWT |
| `JWT_EXPIRATION` | Validade do token em milissegundos |
| `ADMIN_EMAIL` | E-mail do administrador inicial |
| `ADMIN_PASSWORD` | Senha do administrador inicial |
| `ADMIN_NAME` | Nome do administrador inicial |
| `ADMIN_PHONE` | Telefone do administrador inicial |
| `APP_CORS_ALLOWED_ORIGINS` | Origens permitidas para clientes web, separadas por vírgula |

## Estrutura

```text
.
├── .github/workflows/CI.yml
├── .mvn/wrapper/
├── data/
│   ├── distribuidora_mvp.sql
│   ├── Dockerfile
│   ├── Dockerfile.dockerignore
│   ├── docker-compose.yml
│   └── .env.example
├── docs/README.md
├── src/main/       # API e configuração Spring
├── src/test/       # Testes automatizados
├── mvnw
└── pom.xml
```

## Testes

Execute `./mvnw test` (Linux/macOS) ou `./mvnw.cmd test` (Windows) na raiz do projeto.
