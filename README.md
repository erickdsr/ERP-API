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

Em instalação nova, copie o exemplo. Preencha `SPRING_DATASOURCE_PASSWORD` e `JWT_SECRET` com segredos independentes. Use pelo menos 32 bytes aleatórios para o JWT. Preserve o `.env` existente e ajuste as variáveis nele se já estiver configurado.

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Inicie a API e o PostgreSQL:

```powershell
docker compose up --build
```

A API ficará disponível em `http://localhost:8080`. O PostgreSQL será iniciado no banco `system_erp` e os dados serão mantidos no volume `postgres_data`.

Um volume existente não é reinicializado ao subir o Compose. O cadastro automático
do proprietário acontece apenas quando o PostgreSQL cria um volume vazio.

## Executar a API localmente

Use um PostgreSQL acessível pela máquina local. Defina no ambiente do terminal
`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
e `JWT_SECRET`, com um segredo JWT de pelo menos 32 caracteres. A conexão JDBC
é configurada em `src/main/resources/application.properties`.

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

As listagens de clientes, funcionários, fornecedores, estoque, estoque baixo,
movimentações, compras e vendas retornam `Page`, como a listagem de produtos.
Use `page` (inicia em 0), `size` (padrão 20, máximo 100) e `sort` para navegar.
Os registros ficam em `content`; `totalElements` e `totalPages` informam o total.
`includeInactive`, quando disponível, continua com padrão `false`.
Categorias, formas de pagamento e opções de filtro de cidades continuam como listas.

## Perfis e gerente proprietário

Os perfis são `MANAGER`, `SALESPERSON`, `STOCK` e `BUYER`.

Bases existentes podem conservar contas com o perfil Financeiro. A API recusa login, tokens
e novas atribuições de perfis sem suporte. Para restabelecer o acesso de uma conta legada,
um gerente autorizado deve selecionar explicitamente um dos quatro perfis. O seed atualizado
vale para bases novas. A atualização da API preserva os registros e as atribuições existentes.

`owner` pertence à conta de um gerente e aparece no login e nas respostas de
funcionários. Gerentes administram contas dos demais perfis. Somente o
proprietário pode criar outro gerente, promover um funcionário a gerente ou
alterar e excluir contas de gerente. O próprio proprietário pode atualizar seus
dados, mantendo a conta ativa e o perfil `MANAGER`.

### Instalação nova

O PostgreSQL no Compose aplica `data/schema.sql` no primeiro uso de um volume vazio.
Para uma instalação sem Docker, aplique esse arquivo com `psql -X -v ON_ERROR_STOP=1 -f data/schema.sql` na base nova.
A API usa `ddl-auto=validate` e inicialização SQL desativada. O esquema cria os perfis
e um gerente proprietário (`owner=true`) automaticamente:

- E-mail: `owner@erp.local`
- Senha inicial: `ERP@2026!`
- CPF de exemplo: `12345678909`

O PostgreSQL gera um hash BCrypt para a senha ao executar o `INSERT`. Altere a senha e
os dados de exemplo após o primeiro acesso. Em um volume existente, o Compose não
executa novamente o SQL de inicialização.

### Bases existentes

`data/schema.sql` inicializa bases novas. Para usar uma base existente, confira se
ela já possui a estrutura esperada pela aplicação antes de iniciá-la. A aplicação
usa `ddl-auto=validate` e não altera o esquema automaticamente.

### Contratos de acesso e estoque

- Cada token é conferido contra o funcionário ativo, perfil, ID e data de atualização. Faça login novamente
  após alterações cadastrais ou atualização desta versão. A validade padrão é de 24 horas.
  `JWT_EXPIRATION_MS` recebe milissegundos e `expires_in` informa segundos. A renovação exige
  novo `POST /auth/login`. Não existe refresh automático nem endpoint de refresh. Token inválido resulta em `401`, acesso insuficiente em `403`.
- Somente `MANAGER` cria produtos e define o preço de custo. No PUT, `STOCK` deve omitir `costPrice` para manter o custo existente. Somente `MANAGER` recebe `costPrice`, `unitCost`, subtotais de compra e total de compra.
  Os demais perfis autorizados recebem esses campos nulos. Os preços de venda continuam disponíveis no catálogo.
  Consulte a [matriz](memory.md#matriz-de-acesso).
- Omita `employeeId` na criação de vendas e compras. O token identifica o responsável e também quem recebe ou finaliza.
  O preço de venda vem do catálogo. O custo unitário negociado da compra é informado na entrada. O servidor calcula os totais.
- Um saldo inicial positivo gera entrada. `PATCH /stock/{id}` aceita localização e mínimo com produto e saldo inalterados.
  Recebimento e finalização bloqueiam os registros durante a transação. Só operações pendentes aceitam cancelamento.
  Compras recebidas ou canceladas mantêm o histórico após exclusão. Movimentos de compra retornam `purchaseId`.
- A configuração CORS padrão inclui Angular na porta 4200. Ao definir `APP_CORS_ALLOWED_ORIGINS` inclua as origens necessárias.

### Validar com Postman

A [coleção](data/ERP-API.postman_collection.json) contém 54 requisições para as 52 operações
publicadas no OpenAPI. Os cancelamentos criam documentos próprios para preservar os já processados.

1. Use **somente uma base descartável nova**, com proprietário configurado. O fluxo escreve dados e executa exclusões.
2. Crie um ambiente local vazio no Postman. Informe `baseUrl` (padrão `http://localhost:8080`), `email` e `password`
   do proprietário de teste. Defina `employeePassword` para o funcionário sintético. Mantenha senhas e tokens locais.
3. Execute as pastas em ordem, uma única vez por base vazia. Pare no primeiro erro. O login e os cadastros
   fornecem o token e os IDs das próximas chamadas. O saldo esperado é 3 após uma entrada inicial de 2,
   uma compra de 8 e uma venda de 7. Os cancelamentos não alteram esse saldo.
4. Confira as três movimentações e a desativação da compra recebida. Descarte o ambiente de teste após o uso.

## Configuração

| Variável | Descrição |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL. O padrão local aponta para o banco `system_erp`. |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco PostgreSQL. |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco PostgreSQL. |
| `JWT_SECRET` | Segredo HS256 usado para assinar e validar tokens; use pelo menos 32 caracteres. |
| `JWT_EXPIRATION_MS` | Validade do token em milissegundos. O padrão é `86400000` (24 horas). |
| `APP_CORS_ALLOWED_ORIGINS` | Origens permitidas para aplicações web, separadas por vírgula. |

Em volumes existentes, a senha do Compose deve coincidir com a senha já configurada no PostgreSQL.

## Testes

Execute a suíte com o JDK 21:

```powershell
./mvnw test
```

No Windows PowerShell, use `./mvnw.cmd test` ou `./mvnw.cmd verify` para incluir o empacotamento.

`RoutePolicyTest` percorre os métodos e caminhos dos controllers com acesso anônimo e os cinco perfis.
Um interceptor de teste interrompe a execução após os filtros, antes de qualquer escrita.
As regras de negócio, como a hierarquia entre gerentes, têm testes próprios.
`SalePersistenceIntegrationTest` usa H2 e transações distintas para verificar vendas concorrentes
e a confirmação simultânea da mesma compra. `PostgresSchemaIntegrationTest` inicia um
PostgreSQL 17 temporário com Testcontainers, executa `data/schema.sql` e valida o
mapeamento JPA e os dados iniciais. A suíte Maven requer Docker para esse teste.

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
