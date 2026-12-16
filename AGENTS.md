# AGENTS.md — Backend

## Contexto do projeto

Este projeto é um ERP destinado ao gerenciamento de
operações comerciais e administrativas, utilizando
Java, Spring Boot e PostgreSQL.

O desenvolvimento deve priorizar segurança, integridade
dos dados, organização, escalabilidade e manutenção.

## Diretrizes gerais

- Analise a estrutura existente antes de implementar
  qualquer alteração.
- Respeite os padrões arquiteturais e as convenções
  já adotadas no projeto.
- Utilize nomenclaturas em inglês.
- Priorize código simples, legível e consistente.
- Aplique SOLID, Clean Code, DRY, KISS e YAGNI
  quando fizer sentido.
- Evite overengineering e abstrações desnecessárias.
- Não adicione dependências sem uma justificativa técnica.
- Não modifique funcionalidades fora do escopo solicitado.
- Não invente requisitos ou regras de negócio.
- Reutilize implementações existentes quando possível.

## Arquitetura

- Preserve a organização dos pacotes e módulos existentes.
- Mantenha a separação de responsabilidades entre
  controllers, services, repositories, entities,
  DTOs e demais componentes.
- Controllers devem tratar as requisições HTTP.
- Services devem concentrar as regras de negócio.
- Repositories devem tratar o acesso aos dados.
- Evite dependências circulares entre módulos.
- Priorize injeção de dependências via construtor.
- Não exponha entidades diretamente nas respostas da API.

## API REST

- Respeite as convenções REST.
- Utilize os códigos HTTP adequados para cada operação.
- Mantenha consistência na nomenclatura dos endpoints.
- Utilize DTOs para entrada e saída de dados.
- Valide os dados recebidos antes de processá-los.
- Utilize paginação em consultas com grandes volumes.
- Preserve os contratos existentes com o frontend.
- Centralize o tratamento de exceções.
- Retorne mensagens de erro claras e padronizadas.

## Banco de dados

- Preserve a integridade e consistência dos dados.
- Utilize constraints quando necessário.
- Utilize transações em operações que envolvam
  múltiplas alterações dependentes.
- Evite consultas desnecessárias e problemas de N+1.
- Considere índices conforme a necessidade das consultas.
- Utilize BigDecimal para valores monetários.
- Não utilize float ou double para cálculos financeiros.
- Não realize alterações destrutivas no banco sem
  autorização explícita.
- Respeite a estratégia de migrations existente.

## Segurança

- Respeite a implementação existente do Spring Security.
- Valide autenticação e autorização no backend.
- Respeite as permissões de cada perfil de usuário.
- Aplique o princípio do menor privilégio.
- Nunca confie exclusivamente nas validações do frontend.
- Não exponha senhas, tokens ou informações sensíveis.
- Não inclua credenciais diretamente no código-fonte.
- Não enfraqueça mecanismos de segurança para contornar
  problemas de implementação.

## Regras de negócio do ERP

- Preserve a consistência entre os módulos do sistema.
- Garanta a integridade das movimentações de estoque.
- Evite registros e operações duplicadas.
- Garanta a precisão dos cálculos financeiros.
- Valide operações conforme as permissões do usuário.
- Considere os impactos de compras, vendas, estoque
  e financeiro sobre os demais módulos.
- Preserve a rastreabilidade das operações relevantes.
- Não permita inconsistências entre registros relacionados.
- Não presuma regras de negócio que não estejam definidas.

## Testes

- Respeite os padrões de testes existentes.
- Utilize JUnit e Mockito quando aplicável.
- Teste os principais fluxos e regras de negócio.
- Considere cenários de sucesso, erro e casos limites.
- Não remova ou enfraqueça testes para fazer o código passar.
- Execute os testes relacionados às alterações realizadas.

## Documentação

- Mantenha a documentação da API atualizada.
- Respeite os padrões existentes de Swagger/OpenAPI.
- Evite comentários que apenas descrevam o próprio código.
- Documente decisões técnicas e regras de negócio
  quando não forem evidentes.

## Fluxo de trabalho

Antes de implementar:
1. Analise o código existente.
2. Identifique os padrões utilizados.
3. Avalie os impactos da alteração.
4. Identifique possíveis riscos e inconsistências.

Durante a implementação:
1. Preserve a arquitetura existente.
2. Implemente apenas o necessário.
3. Reutilize componentes e serviços existentes.
4. Mantenha consistência com os demais módulos.

Após a implementação:
1. Revise as alterações realizadas.
2. Verifique possíveis regressões.
3. Execute os testes pertinentes.
4. Informe as alterações, impactos e eventuais pendências.

Não realize commits, pushes ou alterações de branches
sem solicitação explícita do desenvolvedor.

## Convenções do backend do GarageOS

### Organização e nomenclatura

- A aplicação é um monólito Spring Boot com Java 21 e Maven. O pacote raiz é
  `com.example.system_erp`. Organize o código por domínio e mantenha as camadas
  dentro do domínio correspondente.
- Os pacotes de domínio são `auth`, `category`, `client`, `employee`,
  `paymentMethod`, `product`, `purchase`, `role`, `sale`, `stock` e `supplier`.
  Cada domínio usa os subpacotes de que precisa entre `controller`, `service`,
  `repository`, `entity`, `dto`, `mapper`, `validator`, `exception` e `enums`.
- Use nomes em inglês e os sufixos da camada, como `ProductController`,
  `ProductService`, `ProductRepository`, `ProductMapper` e `ProductValidator`.
  As entidades usam o nome do domínio, como `Product`. Preserve nomes de
  campos, rotas e valores de enum já usados no JSON ou no banco.
- `config` concentra a configuração web de segurança e os erros compartilhados.
  `security` implementa JWT e integra o cadastro de funcionários à autenticação.
  `deletion` concentra os relatórios de dependências e a exclusão de cadastros.

### Controllers, DTOs e validação

- Controllers usam `@RestController`, `@RequestMapping` e injeção por construtor,
  normalmente com Lombok (`@RequiredArgsConstructor`). As rotas de coleção usam
  substantivos em inglês, geralmente no plural, como `/products` e
  `/payment-methods`. Preserve caminhos estabelecidos como `/stock` e `/auth/login`.
- Modele entradas e saídas em records de `dto`, com nomes como `ProductRequest` e
  `ProductResponse`. Quando a listagem e o detalhe tiverem formatos distintos,
  siga o exemplo de `ClientListResponse` e `ClientDetailsResponse`.
- Use `@Valid` em corpos de requisição e Jakarta Bean Validation nos DTOs para
  validar obrigatoriedade, formato, tamanho e limites. Aplique `@Valid` também
  às coleções aninhadas, como os itens e pagamentos de `SaleRequest`.
- Use os mappers manuais, registrados como `@Component`, para converter DTOs e
  entidades. Os métodos seguem nomes como `toEntity`, `updatedEntity` e
  `toResponse`. `EmployeeMapper` usa `updateEntity` para alterar a entidade
  recebida. Mantenha as regras de negócio nos services e validators.
- Use `@ResponseStatus` para indicar o status HTTP quando necessário. Os POSTs
  de criação retornam `201`, as transições de compra e venda usam `PATCH` e os
  DELETEs podem retornar `200` com o resultado ou `204` sem corpo, conforme o
  contrato de cada recurso. O login usa `ResponseEntity` para definir cabeçalhos.
- Onde estiver disponível, `includeInactive` tem valor padrão `false`. Para
  paginação, `ProductController` é a referência de `Pageable` e `Page<...>`, com
  tamanho padrão 20 e ordenação por `id` ascendente. Preserve o formato de
  resposta dos endpoints existentes ao tratar paginação.
- Documente operações com `@Tag` e `@Operation` e campos dos DTOs com `@Schema`,
  conforme os controllers de negócio. `OpenApiConfig`, no pacote raiz, define
  o esquema de autenticação `bearerAuth`.

### Services, exceções e operações entre domínios

- Os services são classes concretas com `@Service` e dependências por
  construtor. Use `@Transactional` para escritas dependentes e
  `@Transactional(readOnly = true)` nas leituras que acessam e mapeiam entidades.
- Use os validators do domínio para regras como unicidade, transições de status,
  totais de venda e saldo de estoque. O service coordena a validação, as consultas
  e a persistência. As falhas esperadas usam exceções do subpacote `exception`,
  como `ProductNotFoundException` e `SaleBusinessRuleException`.
- As exceções de domínio normalmente estendem `ResponseStatusException`.
  `GlobalExceptionHandler` usa `@RestControllerAdvice` para convertê-las em
  `ApiErrorResponse`, com `status`, `code` e `message`, além de `resource`,
  `dependencies` e `details` quando aplicáveis. `ResourceInUseException` usa
  HTTP `409` e pode incluir os vínculos do registro.
- A confirmação da compra e a finalização da venda registram movimentos pelo
  `StockService.registerMovement` na mesma transação. O método grava o tipo,
  o motivo e os saldos anterior e atual junto com a alteração do estoque.
- Reutilize `DeletionService` para os cadastros que já delegam a ele. O fluxo
  consulta os vínculos para decidir entre exclusão física e desativação e expõe
  um relatório em `/{id}/deletion-report` onde previsto. Compras têm fluxo
  próprio de exclusão em `PurchaseService`.

### Repositories e persistência

- Estenda `JpaRepository<Entidade, TipoDoId>`. Use o tipo do ID definido pela
  entidade, como `Long` para `Product` e `Integer` para `Employee`. Use métodos
  derivados para filtros simples e `@Query` para consultas específicas. Os métodos
  paginados de `ProductRepository` usam `@EntityGraph` para categoria e fornecedor.
- As entidades usam anotações de Jakarta Persistence. O esquema usa tabelas e
  colunas em `snake_case`, chaves geradas com `IDENTITY` e enums persistidos como
  texto. Campos de auditoria usam `Instant` com anotações de timestamp do Hibernate
  quando aplicável. Mantenha `BigDecimal` no Java e `numeric` no PostgreSQL para
  valores monetários, alinhando precisão e escala às colunas do domínio.
- O PostgreSQL é inicializado por `data/schema.sql`, que contém tabelas,
  constraints, índices e dados iniciais. A aplicação usa `ddl-auto=validate` e
  `open-in-view=false`. Ao mudar o mapeamento JPA, verifique a compatibilidade
  com o SQL e o impacto em bancos existentes.

### Autenticação e autorização

- `SecurityConfig` usa Spring Security sem sessão e OAuth2 Resource Server para
  validar tokens Bearer assinados com HS256. `JwtConfig` lê `JWT_SECRET` por meio
  da configuração da aplicação. As origens CORS vêm de `APP_CORS_ALLOWED_ORIGINS`.
- `AuthService` autentica pelo e-mail do funcionário. `UserDetailsServiceImpl`
  carrega a conta e seu perfil. Use o `PasswordEncoder` com BCrypt para senhas.
  Preserve o contrato de login, incluindo `access_token`, `token_type` e
  `expires_in`, e mantenha senhas e hashes fora dos DTOs de resposta.
- Reutilize `RoleNameNormalizer` para converter perfis legados nas autoridades
  canônicas com prefixo `ROLE_`. Consulte a matriz de rotas e métodos em
  `SecurityConfig` ao alterar permissões de `MANAGER`, `SALESPERSON`,
  `STOCK`, `BUYER` ou `FINANCIAL`. Preserve as restrições adicionais, como
  `@PreAuthorize` no DELETE de compras. Os erros `401` e `403` da cadeia de
  filtros são tratados em `SecurityConfig`.
- O atributo `owner` pertence ao funcionário e identifica um único gerente
  proprietário. O script do PostgreSQL provisiona a conta inicial com
  `owner=true`. Os demais funcionários começam com `owner=false`. Preserve a
  validação no backend que reserva a gestão de contas de gerente ao
  proprietário e mantém a conta proprietária ativa com o perfil `MANAGER`.

### Testes automatizados

- Mantenha os testes em `src/test/java/com/example/system_erp`, agrupados pelo
  domínio. Os unitários usam JUnit Jupiter, `MockitoExtension`, `@Mock` e
  `@InjectMocks` quando aplicável. Há testes de services, JWT e normalização de
  perfis.
- Use como referência `AuthFlowIntegrationTest` para login e acesso com JWT,
  `CategorySecurityTest` para permissões HTTP e `SalePersistenceIntegrationTest`
  para persistência de venda, itens, pagamentos e movimentação de estoque.
  Os testes de integração usam `@SpringBootTest` e `@ActiveProfiles("test")`,
  com `MockMvc` quando exercitam a API HTTP.
- O perfil `test` usa H2 em memória no modo PostgreSQL, `ddl-auto=create-drop` e
  desativa a inicialização por SQL. Execute `./mvnw test` ou `./mvnw.cmd test`
  no PowerShell. A CI executa `clean verify` com Java 21.

## Inconsistências observadas no código atual

- **Paginação.** `ProductController` pagina a listagem. Vendas, compras,
  clientes e o histórico de movimentações ainda retornam listas sem paginação,
  embora possam acumular grandes volumes.
- **Consultas relacionadas.** `SaleService.list` e `PurchaseService.list`
  buscam os registros e os mappers percorrem coleções `LAZY` de itens e, nas
  vendas, de pagamentos. Esse caminho pode gerar consultas N+1.
- **Formato de erros.** Falhas de Bean Validation e JSON inválido ficam a cargo
  do tratamento padrão do Spring. Além disso, toda
  `DataIntegrityViolationException` assume o código `RESOURCE_IN_USE` com
  mensagem de exclusão, inclusive quando uma gravação viola uma constraint.
  O JSON escrito por `SecurityConfig` contém apenas `status`, `code` e `message`.
- **Rastreabilidade do estoque.** `StockService.update`, chamado pelo
  `PATCH /stock/{id}`, permite alterar a quantidade diretamente, sem gravar
  `StockMovement` nesse fluxo.
- **Credenciais iniciais.** O `data/schema.sql` contém o hash da senha inicial
  do proprietário. O `docker-compose.yml` fixa credenciais de desenvolvimento
  do PostgreSQL.
- **Evolução e verificação do esquema.** O script usa `CREATE TABLE IF NOT EXISTS`
  para inicializar tabelas ausentes. Mudanças em tabelas existentes incluem
  alterações explícitas, como a introdução de `employees.owner`.
  A suíte com H2 gera o esquema via Hibernate,
  sem exercitar o `data/schema.sql`, os índices específicos do PostgreSQL ou a
  atualização de um banco existente.
- **Nomenclatura.** `paymentMethod` é o único pacote de domínio com maiúscula.
  `EmplyeeServiceTest` contém um erro de grafia, e
  nomes de métodos em testes como `AuthServiceTest` misturam inglês e português.
