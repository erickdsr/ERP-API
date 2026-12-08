# GarageOS Backend

API REST para gestão de distribuidoras e oficinas automotivas. Este repositório contém somente o backend Java; qualquer aplicação cliente pode consumir a API separadamente.

## Tecnologias

- Java 21 e Spring Boot 3.5;
- Spring Web, Security, Data JPA e Bean Validation;
- PostgreSQL 17;
- JWT e BCrypt;
- Swagger/OpenAPI;
- Maven e Docker Compose.

## Funcionalidades

- Autenticação JWT e autorização por perfis;
- clientes, funcionários e fornecedores;
- categorias, produtos e estoque;
- compras, vendas e formas de pagamento;
- movimentações e regras de exclusão segura;
- documentação interativa da API.

Os módulos Java estão organizados por domínio em `backend/src/main/java/com/distribuidora/system_oficina`.

## Configuração local

1. Inicie o PostgreSQL com `docker compose up -d postgres` ou use uma instância PostgreSQL local.
2. Na pasta `backend`, configure no ambiente do terminal as variáveis de banco e JWT listadas abaixo e execute:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

A API fica disponível em `http://localhost:8080`. A documentação Swagger fica em `http://localhost:8080/swagger-ui/index.html`.

## Executar com Docker Compose

Copie `.env.example` para `.env`, defina valores seguros para `JWT_SECRET` e `ADMIN_PASSWORD` e execute:

```powershell
docker compose up --build
```

Isso inicia somente a API e o PostgreSQL. O banco usa o volume persistente `postgres_data`.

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
├── backend/
│   ├── database/       # Script SQL de referência
│   ├── src/main/       # API e configuração Spring
│   ├── src/test/       # Testes automatizados
│   ├── Dockerfile
│   ├── mvnw
│   └── pom.xml
├── docker-compose.yml
├── .env.example
└── README.md
```

## Testes

Na pasta `backend`, execute `./mvnw test` (Linux/macOS) ou `./mvnw.cmd test` (Windows).
