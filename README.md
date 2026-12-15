# Order API – Gestão de pedidos para representante comercial

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-green) ![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue) ![Flyway](https://img.shields.io/badge/Flyway-migrations-red) ![Docker](https://img.shields.io/badge/Docker-compose-2496ED)

API REST que substitui o controle de pedidos feito pelo WhatsApp por um sistema com regras de negócio, banco relacional versionado e autenticação com JWT.

Projeto feito para um **cliente real**: um representante comercial da região que vende para **duas empresas diferentes**. Participei de todas as etapas: entrevista com o cliente, modelagem do processo (BPMN), modelagem do banco e implementação.

---

## O problema

O representante recebia pedidos por WhatsApp e controlava tudo pela conversa. Na prática, ele não conseguia responder rápido a perguntas básicas:

- Quem fez cada pedido e o que foi pedido?
- Quando o pedido foi feito e em que situação ele está?
- De qual cliente e cidade veio o pedido?
- Qual fornecedor atende cada produto, e em qual prazo?

Com catálogos grandes de duas empresas diferentes, pedidos se perdiam e o histórico de preços não existia.

## A solução

Uma API que centraliza **clientes, fornecedores, produtos (com marcas e categorias), localização (estado/cidade) e pedidos** em um banco PostgreSQL, com as regras de negócio no back-end e acesso protegido por login.

```
Cliente (cidade/UF) ──< Pedido ──< ItemPedido >── Produto >── Marca
                                                     │
                                       Categoria >───┤
                                                     └── Fornecedor (prazo de entrega)
```

---

## Decisões técnicas

### 1. Banco versionado com Flyway
Todo o schema nasce de migrations SQL (`src/main/resources/db/migration`), e o Hibernate roda com `ddl-auto=validate`, ou seja, **ele só confere** se as entidades batem com o banco e nunca altera tabelas sozinho.
Por quê: em produção, mudanças no banco precisam ser rastreáveis, revisáveis e repetíveis em qualquer ambiente. Migrations já aplicadas nunca são editadas: correções viram uma nova versão (ex.: a V6 renomeia `users` para `usuarios`).

As regras de integridade também ficam no banco, não só no Java:
- `UNIQUE` em CNPJ de cliente e fornecedor, nomes de marca e categoria, e login de usuário
- `CHECK` de formato e domínio (CNPJ com 14 dígitos, UF com 2 letras, quantidade > 0, status e role válidos)
- Índices nas chaves estrangeiras mais consultadas

### 2. Snapshot de preço no item do pedido
Cada `ItemPedido` grava o **preço do produto no momento da venda**, em vez de apontar para o preço atual do produto.
Por quê: tabelas de preço mudam com frequência. Se o fornecedor reajustar o produto amanhã, os pedidos antigos continuam com o valor que foi negociado. Isso preserva o histórico financeiro.

### 3. Regras de status do pedido
Status possíveis: `PENDENTE`, `PROCESSANDO`, `FINALIZADO` e `CANCELADO`.
- Todo pedido nasce `PENDENTE`.
- **Só pedidos `PENDENTE` podem ser alterados ou excluídos.** Depois que o pedido entra em processamento, ele vira registro histórico.
- Uma violação de regra de negócio retorna **HTTP 422** com mensagem clara.

### 4. Autenticação stateless com Spring Security + JWT
- `POST /auth/login` confere login e senha e devolve um **token JWT** assinado (HMAC256), válido por **3 horas**.
- As demais rotas exigem o header `Authorization: Bearer <token>`. Um filtro (`SecurityFilter`) valida o token a cada requisição; o servidor não guarda sessão.
- Senhas são salvas apenas como **hash BCrypt**, nunca em texto puro.
- O segredo de assinatura do token e as credenciais do banco vêm de **variáveis de ambiente**, nunca do código.

### 5. Usuário único
O sistema é de uso pessoal do representante, então existe **um único usuário (ADMIN)**.
`POST /auth/register` só funciona enquanto a tabela de usuários está vazia: o primeiro cadastro cria o administrador e, a partir daí, a rota responde **403**. Isso evita que qualquer pessoa crie uma conta e acesse os pedidos.

### 6. Camadas e DTOs
`Controller → Service → Repository`, com DTOs separados para entrada (`RequestDTO`, validados com Bean Validation) e saída (`ResponseDTO`). As regras de negócio ficam nos Services; os Controllers só cuidam de HTTP.

### 7. Tratamento global de erros
Um `@ControllerAdvice` padroniza as respostas de erro em JSON (`status` + `message`):

| Situação | HTTP |
|---|---|
| JSON inválido, parâmetro com tipo errado, validação | 400 |
| Sem token, token inválido/expirado, login ou senha incorretos | 401 |
| Ação não permitida (ex.: cadastro de um segundo usuário) | 403 |
| Recurso não encontrado / rota inexistente | 404 |
| Método HTTP não suportado | 405 |
| Registro duplicado ou em uso | 409 |
| Content-Type não suportado | 415 |
| Regra de negócio violada | 422 |
| Erro inesperado (com log, sem expor detalhes) | 500 |

---

## Tecnologias

Java 21 · Spring Boot 4 · Spring Web · Spring Data JPA / Hibernate · Bean Validation · Spring Security · JWT (auth0 java-jwt) · BCrypt · PostgreSQL 16 · Flyway · Lombok · Springdoc OpenAPI (Swagger) · Docker / Docker Compose · Maven

---

## Como rodar

### Opção 1 – Docker (recomendado, ~1 minuto)
Pré-requisito: Docker Desktop.

```bash
git clone https://github.com/PedroFranceschi11/Order-api-pedroFranceschi.git
cd Order-api-pedroFranceschi
cp .env.example .env        # defina DB_PASSWORD e um JWT_SECRET longo
docker compose up --build
```

O compose sobe o PostgreSQL e, quando o banco fica saudável, a API. O Flyway cria as tabelas automaticamente na primeira execução.

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui/index.html`

### Opção 2 – Local (sem Docker)
Pré-requisitos: JDK 21 e PostgreSQL com um banco `order_api` criado. Defina as variáveis de ambiente `DB_URL`, `DB_USER`, `DB_PASSWORD` e `JWT_SECRET` e rode:

```bash
./mvnw spring-boot:run
```

### Primeiro acesso

```bash
# 1. Cria o usuário (só funciona uma vez, com o banco vazio)
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"login":"representante","password":"SenhaForte123"}'

# 2. Faz login e recebe o token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"representante","password":"SenhaForte123"}'
# -> {"login":"representante","token":"eyJhbGciOi..."}

# 3. Usa o token nas demais rotas
curl http://localhost:8080/pedidos -H "Authorization: Bearer <token>"
```

---

## Principais endpoints

| Recurso | Endpoints | Acesso |
|---|---|---|
| Autenticação | `POST /auth/register` · `POST /auth/login` | Público |
| Pedidos | `GET /pedidos` · `GET /pedidos/{id}` · `GET /pedidos/cliente/{clienteId}` · `POST /pedidos` · `PUT /pedidos/{id}` · `DELETE /pedidos/{id}` | Token |
| Produtos | CRUD em `/produtos` + busca por nome e por categoria | Token |
| Clientes / Fornecedores | CRUD + busca por nome | Token |
| Marcas / Categorias | CRUD + busca por nome | Token |
| Estados / Cidades | Consulta de estados; cidades por estado | Token |

Exemplo – criar pedido:
```http
POST /pedidos
Authorization: Bearer <token>
Content-Type: application/json

{
  "clienteId": 1,
  "itens": [
    { "produtoId": 3, "quantidade": 10 },
    { "produtoId": 7, "quantidade": 2 }
  ]
}
```
A resposta traz o pedido com status `PENDENTE`, o preço unitário congelado e o subtotal de cada item.

---

## Estrutura

```
src/main/java/com/pedrofranceschi/orderapi
├── controller       # endpoints REST (inclui /auth)
├── dto              # objetos de entrada e saída
├── entities         # entidades JPA e enums
├── exceptions       # exceções de negócio
├── infra            # tratamento global de erros
│   └── security     # SecurityConfig, SecurityFilter, TokenService
├── repositories     # Spring Data JPA
└── services         # regras de negócio (inclui AuthService)
src/main/resources
├── db/migration     # migrations Flyway (V1 ... V6)
└── application.properties
```

---

## Roadmap

- [x] Modelagem do processo (BPMN) e do banco (conceitual, lógico e físico)
- [x] Schema versionado com Flyway e restrições de integridade no banco
- [x] CRUD de clientes, fornecedores, produtos, marcas, categorias e localização
- [x] Pedidos com itens, snapshot de preço e bloqueio de edição fora de `PENDENTE`
- [x] Tratamento global de exceções com respostas padronizadas
- [x] Autenticação com Spring Security + JWT, senhas com BCrypt e usuário único
- [x] Docker Compose (API + PostgreSQL) e configuração por variáveis de ambiente
- [ ] Testes unitários (JUnit 5 + Mockito) e de integração (Testcontainers)
- [ ] Transições de status validadas (`PATCH /pedidos/{id}/status`)
- [ ] Paginação nas listagens e erros de validação detalhados por campo
- [ ] Pipeline de CI com GitHub Actions
- [ ] Deploy em nuvem com Swagger público
- [ ] Relatórios: vendas por cliente e por mês; comissão por empresa representada

---

## Autor

**Pedro Franceschi**, estudante de Análise e Desenvolvimento de Sistemas, desenvolvedor back-end Java.
[LinkedIn](https://www.linkedin.com/in/pedro-franceschi11/) · [GitHub](https://github.com/PedroFranceschi11)
