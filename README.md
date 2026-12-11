# ERP API

API REST de um sistema ERP para administrar operações comerciais e dados de negócio. O projeto oferece serviços de autenticação, cadastros, catálogo de produtos, estoque, compras e vendas, sem depender de um segmento comercial específico.

## Funcionalidades

- Autenticação com JWT e autorização por perfis;
- cadastro e consulta de clientes, funcionários, fornecedores e categorias;
- gerenciamento de produtos e formas de pagamento;
- controle de estoque e registro de movimentações;
- registro, consulta e atualização do ciclo de compras e vendas;
- exclusão segura de registros com histórico relacionado;
- documentação OpenAPI e monitoramento de saúde com Spring Boot Actuator.

## Tecnologias

- Java 21 e Spring Boot 4;
- Spring Web MVC, Spring Security, OAuth2 Resource Server, Spring Data JPA e Bean Validation;
- PostgreSQL 17 para execução local e Docker;
- H2 para testes de integração;
- JWT, BCrypt, Springdoc OpenAPI e Maven.

## Requisitos

- JDK 21;
- Docker e Docker Compose para iniciar o banco de dados;
- arquivo `.env` com as variáveis de ambiente necessárias.

## Executar com Docker Compose

Copie o arquivo de exemplo e configure um segredo JWT aleatório com pelo menos 32 caracteres:

```powershell
Copy-Item .env.example .env
```

Inicie a API e o PostgreSQL:

```powershell
docker compose up --build
```

A API ficará disponível em `http://localhost:8080`. O PostgreSQL será iniciado no banco `system_erp` e os dados serão mantidos no volume `postgres_data`.

Se você já tiver um volume criado pela configuração anterior, o PostgreSQL não renomeia automaticamente o banco existente `system_oficina`. Antes de subir o backend com esse volume, renomeie o banco existente para `system_erp` ou migre os dados para um novo volume.

## Executar a API localmente

Inicie somente o banco de dados:

```powershell
docker compose up -d postgres
```

Defina no ambiente do terminal as variáveis `SPRING_DATASOURCE_PASSWORD` e `JWT_SECRET`, com um segredo de pelo menos 32 caracteres. As demais configurações de conexão usam os valores locais padrão descritos em `src/main/resources/application.properties`.

Inicie a aplicação com o Maven Wrapper:

```powershell
./mvnw spring-boot:run
```

No Windows PowerShell, use `./mvnw.cmd spring-boot:run`.

## Endpoints úteis

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`;
- OpenAPI: `http://localhost:8080/v3/api-docs`;
- estado da aplicação: `http://localhost:8080/actuator/health`;
- autenticação: `POST /auth/login`.

Após autenticar, envie o token retornado como `Authorization: Bearer <token>` nas chamadas protegidas. O endpoint de login retorna `access_token`, `token_type` e `expires_in`.

## Perfis e gerente proprietário

Os perfis são `MANAGER`, `SALESPERSON`, `STOCK`, `BUYER` e `FINANCIAL`.
`FINANCIAL` está disponível no cadastro de funcionários. As permissões
financeiras serão definidas com os endpoints do módulo.

`owner` pertence à conta de um gerente e aparece no login e nas respostas de
funcionários. Gerentes administram contas dos demais perfis. Somente o
proprietário pode criar outro gerente, promover um funcionário a gerente ou
alterar e excluir contas de gerente. O próprio proprietário pode atualizar seus
dados, mantendo a conta ativa e o perfil `MANAGER`.

Em um volume novo do Docker Compose, o PostgreSQL executa o script na primeira
subida. O script cria automaticamente `admin@email.com` como gerente ativo
com `owner=true` e grava a senha inicial como hash BCrypt. As demais
contas começam com `owner=false`. Depois do primeiro login, troque a senha do
proprietário no cadastro de funcionários antes de disponibilizar a API na rede.
A API também executa o script ao subir. As execuções seguintes preservam a senha.

Bancos que ainda usam a estrutura anterior de perfis exigem uma migração
separada antes da atualização.

## Configuração

| Variável | Descrição |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL. O padrão local aponta para o banco `system_erp`. |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco PostgreSQL. |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco PostgreSQL. |
| `JWT_SECRET` | Segredo HS256 usado para assinar e validar tokens; use pelo menos 32 caracteres. |
| `JWT_EXPIRATION_MS` | Validade do token em milissegundos. O padrão é `86400000` (24 horas). |
| `APP_CORS_ALLOWED_ORIGINS` | Origens permitidas para aplicações web, separadas por vírgula. |

O arquivo `.env.example` contém valores de exemplo para iniciar com Docker Compose. Substitua o segredo de exemplo antes de usar a aplicação fora do ambiente local.

## Testes

Execute a suíte com o JDK 21:

```powershell
./mvnw test
```

No Windows PowerShell, use `./mvnw.cmd test`.

## Estrutura do projeto

```text
.
├── data/schema.sql                 # Esquema do PostgreSQL
├── src/main/java/com/example/system_erp
│   ├── auth/                       # Login e autenticação
│   ├── client/                     # Clientes
│   ├── employee/                   # Funcionários e perfis
│   ├── product/                    # Produtos e categorias
│   ├── purchase/                   # Compras
│   ├── sale/                       # Vendas e pagamentos
│   ├── stock/                      # Estoque e movimentações
│   └── supplier/                   # Fornecedores
├── src/main/resources/             # Configuração da aplicação
├── src/test/                       # Testes automatizados
├── docker-compose.yml
├── Dockerfile
└── pom.xml
```
