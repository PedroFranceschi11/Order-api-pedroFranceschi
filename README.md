# Order API – Gestão de pedidos para representante comercial

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-green) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue) ![Flyway](https://img.shields.io/badge/Flyway-migrations-red) ![Docker](https://img.shields.io/badge/Docker-compose-2496ED)

API REST que substitui o controle de pedidos feito pelo WhatsApp por um sistema com regras de negócio, banco relacional versionado e autenticação.

Projeto feito para um **cliente real**: um representante comercial da região que vende para **duas empresas diferentes**. Participei de todas as etapas: entrevista com o cliente, modelagem do processo (BPMN), modelagem do banco e implementação.

**Status do projeto:** Em desenvolvimento ativo (implementando autenticação JWT em TokenService).

---

## O problema

O representante recebia pedidos por WhatsApp e controlava tudo pela conversa. Na prática, ele não conseguia responder rápido a perguntas básicas:

- Quem fez cada pedido e o que foi pedido?
- Quando o pedido foi feito e em que situação ele está?
- De qual cliente e cidade veio o pedido?
- Qual fornecedor atende cada produto, e em qual prazo?

Com catálogos grandes de duas empresas diferentes, pedidos se perdiam e o histórico de preços não existia.

## A solução

Uma API que centraliza **clientes, fornecedores, produtos (com marcas e categorias), localização (estado/cidade) e pedidos** em um banco PostgreSQL, com as regras de negócio no back-end.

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
Por quê: em produção, mudanças no banco precisam ser rastreáveis, revisáveis e repetíveis em qualquer ambiente.

As regras de integridade também ficam no banco, não só no Java:
- `UNIQUE` em CNPJ de cliente e fornecedor e em nomes de marca e categoria
- `CHECK` de formato (CNPJ com 14 dígitos, UF com 2 letras maiúsculas, quantidade > 0, status válido)
- Índices nas chaves estrangeiras mais consultadas

### 2. Snapshot de preço no item do pedido
Cada `ItemPedido` grava o **preço do produto no momento da venda**, em vez de apontar para o preço atual do produto.
Por quê: tabelas de preço mudam com frequência. Se o fornecedor reajustar o produto amanhã, os pedidos antigos continuam com o valor que foi negociado. Isso preserva o histórico financeiro e evita divergência de comissão.

### 3. Regras de status do pedido
Status possíveis: `PENDENTE`, `PROCESSANDO`, `FINALIZADO` e `CANCELADO`.
- Todo pedido nasce `PENDENTE`.
- **Só pedidos `PENDENTE` podem ser alterados ou excluídos.** Depois que o pedido entra em processamento, ele vira registro histórico.
- Uma violação de regra de negócio retorna **HTTP 422** com mensagem clara.

### 4. Camadas e DTOs
`Controller → Service → Repository`, com DTOs separados para entrada (`RequestDTO`, validados com Bean Validation) e saída (`ResponseDTO`). As regras de negócio ficam nos Services; os Controllers só cuidam de HTTP.

### 5. Tratamento global de erros
Um `@ControllerAdvice` padroniza todas as respostas de erro:

| Situação | HTTP |
|---|---|
| Recurso não encontrado / rota inexistente | 404 |
| JSON inválido, parâmetro com tipo errado, validação | 400 |
| Registro duplicado ou em uso | 409 |
| Regra de negócio violada | 422 |
| Método HTTP não suportado | 405 |
| Content-Type não suportado | 415 |
| Erro inesperado (com log, sem expor detalhes) | 500 |

### 6. Segurança com Spring Security + JWT *(em implementação)*
- Login devolve um token JWT; as demais rotas exigem `Authorization: Bearer <token>`.
- Senhas armazenadas com BCrypt.
- API stateless (sem sessão no servidor).
- Credenciais do banco e segredo do JWT lidos de **variáveis de ambiente**, nunca do código.

---

## Tecnologias

Java 21 · Spring Boot · Spring Web · Spring Data JPA / Hibernate · Bean Validation · Spring Security + JWT · PostgreSQL · Flyway · Lombok · Springdoc OpenAPI (Swagger) · Docker / Docker Compose · Maven

---

## Como rodar

> **Nota:** A estrutura do `Dockerfile`, `docker-compose.yml` e das migrations Flyway já está configurada, mas o build da aplicação ainda não compila porque a implementação da geração e validação de tokens em `TokenService.java` está em andamento.

### Opção 1 – Docker (recomendado, ~1 minuto)
Pré-requisito: Docker Desktop.

```bash
git clone https://github.com/PedroFranceschi11/Order-api-pedroFranceschi.git
cd Order-api-pedroFranceschi
cp .env.example .env        
docker compose up --build
```

O compose sobe o PostgreSQL e a API. O Flyway cria as tabelas automaticamente na primeira execução.

- API: `http://localhost:8080`
- Documentação (Swagger): `http://localhost:8080/swagger-ui/index.html`

### Opção 2 – Local (sem Docker)
Pré-requisitos: JDK 21 e PostgreSQL com um banco `order_api` criado.

```bash
export DB_URL=jdbc:postgresql://localhost:5432/order_api
export DB_USER=postgres
export DB_PASSWORD=sua_senha
export JWT_SECRET=um_segredo_longo
./mvnw spring-boot:run
```
No Windows (PowerShell), use `$env:DB_PASSWORD="sua_senha"` no lugar de `export`.

### Testes
```bash
./mvnw test
```

---

## Principais endpoints

| Recurso | Endpoints |
|---|---|
| Pedidos | `GET /pedidos` · `GET /pedidos/{id}` · `GET /pedidos/cliente/{clienteId}` · `POST /pedidos` · `PUT /pedidos/{id}` · `DELETE /pedidos/{id}` |
| Produtos | CRUD em `/produtos` + busca por nome e por categoria |
| Clientes / Fornecedores | CRUD + busca por nome |
| Marcas / Categorias | CRUD + busca por nome |
| Estados / Cidades | Consulta de estados; cidades por estado |

Exemplo – criar pedido:
```http
POST /pedidos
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
├── controller     # endpoints REST
├── dto            # objetos de entrada e saída
├── entities       # entidades JPA e enums
├── exceptions     # exceções de negócio
├── infra          # tratamento global de erros
├── repositories   # Spring Data JPA
└── services       # regras de negócio
src/main/resources
├── db/migration   # migrations Flyway (V1, V2, ...)
└── application.properties
```

---

## Roadmap

- [x] Modelagem do processo (BPMN) e do banco (conceitual, lógico e físico)
- [x] Schema versionado com Flyway e restrições de integridade no banco
- [x] CRUD de clientes, fornecedores, produtos, marcas, categorias e localização
- [x] Pedidos com itens, snapshot de preço e bloqueio de edição fora de `PENDENTE`
- [x] Tratamento global de exceções com respostas padronizadas
- [ ] Autenticação com Spring Security + JWT *(em andamento)*
- [ ] Transições de status validadas (`PATCH /pedidos/{id}/status`)
- [ ] Testes unitários (JUnit 5 + Mockito) e de integração (Testcontainers)
- [ ] Paginação nas listagens
- [ ] Pipeline de CI com GitHub Actions
- [ ] Deploy em nuvem com Swagger público
- [ ] Relatórios: vendas por cliente e por mês; comissão por empresa representada
- [ ] Importação de tabela de preços dos fornecedores (CSV/Excel) com relatório de erros

---

## Autor

**Pedro Franceschi**, estudante de Análise e Desenvolvimento de Sistemas, desenvolvedor back-end Java.
[LinkedIn](https://www.linkedin.com/in/pedro-franceschi11/) · [GitHub](https://github.com/PedroFranceschi11)
