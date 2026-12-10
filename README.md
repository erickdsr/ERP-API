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

Copie `.env.example` para `.env` e defina um `JWT_SECRET` seguro com pelo menos 32 caracteres.

Inicie o PostgreSQL pelo Docker Compose:

```powershell
docker compose up -d postgres
```

Para executar a API localmente, configure no terminal as variáveis de banco e JWT listadas abaixo e execute na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

A API fica disponível em `http://localhost:8080`. O Swagger fica em `http://localhost:8080/swagger-ui/index.html`, e a saúde da aplicação em `http://localhost:8080/actuator/health`.

## Executar tudo com Docker Compose

```powershell
docker compose up --build
```

Isso inicia a API e o PostgreSQL. O banco usa o volume persistente `postgres_data`.

A API atua como OAuth2 Resource Server e recebe access tokens no cabecalho `Authorization: Bearer <token>`. O endpoint `/auth/login` autentica os usuarios e retorna `access_token`, `token_type` e `expires_in` em formato compativel com resposta OAuth2.

## Variáveis de ambiente

| Variável | Uso |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco |
| `JWT_SECRET` | Segredo HS256 usado para emitir e validar JWT Bearer |
| `JWT_EXPIRATION` | Validade do access token em milissegundos |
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
