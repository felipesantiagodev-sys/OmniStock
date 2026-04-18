# OmniStock — Design Spec
**Data:** 2026-04-18  
**Stack:** Spring Boot 3.4.5 (Java 17) + Angular 19 + PostgreSQL  
**Autenticação:** JWT (sessionStorage)

---

## 1. Estrutura do Projeto (Monorepo)

```
OmniStock/
├── backend/
│   ├── src/main/java/com/projeto/omnistock/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   ├── dto/
│   │   └── security/
│   └── pom.xml
└── frontend/
    ├── src/app/
    │   ├── core/         (interceptors, guards, auth service)
    │   ├── shared/       (componentes reutilizáveis)
    │   └── modules/
    │       ├── auth/
    │       ├── home/
    │       ├── vendas/
    │       ├── caixa/
    │       ├── produtos/
    │       ├── clientes/
    │       ├── estoque/
    │       ├── financeiro/
    │       ├── pagamentos/
    │       └── livro-caixa/
    └── package.json
```

Backend roda na porta **8080**, Angular na **4200** em dev. Em produção, o build Angular é servido via `src/main/resources/static`.

---

## 2. Entidades do Banco de Dados (PostgreSQL)

| Entidade | Campos principais |
|---|---|
| `Usuario` | id, login, senha (bcrypt), perfil (ADMIN/VENDEDOR) |
| `Loja` | id, nome, cnpj, endereco, telefone |
| `Produto` | id, nome, codigo, preco_custo, preco_venda, estoque_atual, estoque_minimo |
| `Cliente` | id, nome, cpf, telefone, email |
| `Venda` | id, data, vendedor_id, cliente_id, status (ABERTA/CANCELADA/CONCLUIDA), total, lucro_bruto |
| `ItemVenda` | id, venda_id, produto_id, quantidade, preco_unitario |
| `Pagamento` | id, venda_id, tipo (PIX/DINHEIRO/CREDITO/DEBITO), valor, parcelas |
| `Caixa` | id, abertura, fechamento, operador_id, valor_inicial, valor_final |
| `MovimentoCaixa` | id, caixa_id, tipo (VENDA/SANGRIA/ESTORNO), valor, data |
| `MovimentoEstoque` | id, produto_id, tipo (ENTRADA/SAIDA), quantidade, data |

---

## 3. Endpoints REST

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/auth/login` | Retorna JWT + perfil |
| GET/POST/PUT/DELETE | `/api/produtos` | CRUD produtos |
| GET/POST/PUT/DELETE | `/api/clientes` | CRUD clientes |
| GET/POST/PUT/DELETE | `/api/vendas` | CRUD vendas |
| GET/POST | `/api/vendas/{id}/itens` | Itens de uma venda |
| GET/POST | `/api/caixa` | Abertura/fechamento de caixa |
| GET/POST | `/api/caixa/{id}/movimentos` | Movimentos do caixa |
| GET | `/api/estoque/movimentos` | Histórico de movimentos |
| POST | `/api/estoque/entrada` | Entrada de estoque |
| GET | `/api/financeiro/resumo` | Resumo financeiro |
| GET | `/api/livro-caixa` | Extrato de movimentos |
| GET/PUT | `/api/loja` | Dados da loja |
| GET/POST/PUT/DELETE | `/api/pagamentos` | CRUD pagamentos |

---

## 4. Segurança JWT

**Fluxo:**
1. Angular envia `POST /auth/login` com `{login, senha}`
2. Backend valida credenciais, retorna `{token, expiresIn, perfil}`
3. Angular armazena token no `sessionStorage`
4. `JwtInterceptor` anexa `Authorization: Bearer <token>` em todo request
5. Backend tem `JwtFilter` que valida o token a cada request
6. Token descartado ao fechar o browser (sessionStorage)

**Perfis:**
- `ADMIN` — acesso total (Editar Loja, Opções, Financeiro, todos os módulos)
- `VENDEDOR` — acesso a Vendas, Caixa, Produtos, Clientes, Estoque

**Guards Angular:**
- `AuthGuard` — protege todas as rotas autenticadas
- `RoleGuard` — protege rotas exclusivas de ADMIN

---

## 5. Frontend (Angular 19)

**Tema visual:**
- Navbar: azul escuro `#0d1b4b`, texto branco
- Fundo conteúdo: cinza claro `#f0f0f0`
- Biblioteca: Angular Material

**Navbar:** OmniStock | Inicio | Minha Loja | Resultados | (direita) Instalar | Opções | Sair

**Telas:**

| Módulo | Funcionalidade |
|---|---|
| Login | Formulário login/senha, link "Esqueci a senha" (sem funcionalidade) |
| Home | Grid 2x5 com ícones dos 10 módulos |
| Vendas | Tabela com filtros (Recentes/Em Aberto/Canceladas), busca, filtro Mês/Ano, colunas: Data+Vendedor, Número+Código, Cliente, Pagamento, Faturado+Lucro bruto |
| Caixa | Lista abertura/fechamento com Valor Inicial, Vendas, Estorno/Sangria, Em Caixa; botões Abrir Caixa e Pagamentos |
| Produtos | CRUD com tabela paginada e formulário modal |
| Clientes | CRUD com tabela paginada e formulário modal |
| Estoque | Tabela de movimentos entrada/saída por produto |
| Financeiro | Resumo de faturamento e lucro por período |
| Pagamentos | Listagem de pagamentos filtrada por tipo e período |
| Livro Caixa | Extrato cronológico de movimentos do caixa |
| Editar Loja | Formulário com dados da loja (ADMIN only) |

---

## 6. Decisões Técnicas

- Backend usa **Spring Boot 3.4.5**, Java 17, Spring Security, Spring Data JPA, PostgreSQL
- JWT gerado com `io.jsonwebtoken` (jjwt)
- Frontend usa **Angular 19** com Angular Material, HttpClient, Reactive Forms
- CORS configurado no backend para permitir `localhost:4200` em dev
- Senhas armazenadas com **BCrypt**
- Banco de dados criado via **Flyway** (migrations versionadas)
