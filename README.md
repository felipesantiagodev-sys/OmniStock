# OmniStock

Sistema de gestão de estoque e vendas para pequenos comércios. Interface web moderna com painel completo de módulos: vendas, caixa, produtos, clientes, estoque, financeiro e muito mais.

---

## Tecnologias

| Camada | Stack |
|--------|-------|
| Backend | Java 17 · Spring Boot 3.4.5 · Spring Security · Spring Data JPA |
| Banco | PostgreSQL · Flyway (migrations versionadas) |
| Autenticação | JWT stateless (jjwt 0.12.x) · BCrypt |
| Frontend | Angular 19 (standalone components) · Angular Material |

---

## Arquitetura

```
OmniStock/
├── backend/          ← API REST Spring Boot
│   └── src/main/java/com/projeto/omnistock/
│       ├── controller/   REST endpoints finos
│       ├── service/      Lógica de negócio (@Transactional)
│       ├── repository/   Spring Data JPA
│       ├── model/        Entidades JPA + enums
│       ├── dto/          Records Java para request/response
│       ├── security/     JwtUtil · JwtFilter · UserDetailsServiceImpl
│       └── config/       SecurityConfig (stateless) · CorsConfig
└── frontend/         ← SPA Angular 19
    └── src/app/
        ├── core/         AuthService · JwtInterceptor · Guards
        └── modules/      10 módulos lazy-loaded
```

### Fluxo de autenticação

```
Angular → POST /auth/login {login, senha}
Backend → valida credenciais (BCrypt) → gera JWT
Angular → armazena token no sessionStorage
Angular → envia Authorization: Bearer <token> em todo request
Backend → JwtFilter valida token a cada request
```

### Perfis de acesso

| Perfil | Acesso |
|--------|--------|
| `ADMIN` | Todos os módulos + Editar Loja + Financeiro |
| `VENDEDOR` | Vendas · Caixa · Produtos · Clientes · Estoque |

---

## Módulos

| Módulo | Funcionalidade |
|--------|---------------|
| **Vendas** | Listagem com filtros (Recentes/Em Aberto/Canceladas), busca, filtro Mês/Ano |
| **Caixa** | Abertura/fechamento de caixa, movimentos (Sangria/Estorno) |
| **Produtos** | CRUD completo com formulário modal |
| **Clientes** | CRUD completo com formulário modal |
| **Estoque** | Histórico de entradas e saídas por produto |
| **Financeiro** | Resumo de faturamento e lucro por período *(ADMIN)* |
| **Pagamentos** | Listagem de pagamentos por tipo (PIX/Dinheiro/Crédito/Débito) |
| **Livro Caixa** | Extrato cronológico de movimentos do caixa |
| **Editar Loja** | Dados da loja (nome, CNPJ, endereço, telefone) *(ADMIN)* |

---

## Como rodar

### Pré-requisitos
- Java 17+
- Node.js 18+
- PostgreSQL rodando localmente

### Backend

```bash
# 1. Criar o banco de dados
createdb omnistock

# 2. Subir o backend (Flyway cria as tabelas automaticamente)
cd backend
./mvnw spring-boot:run
```

O backend sobe em `http://localhost:8080`.

**Variáveis de ambiente opcionais:**
```
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=<seu-secret-seguro>
```

**Login padrão:** `admin` / `admin123`

### Frontend

```bash
cd frontend
npm install
ng serve
```

O frontend sobe em `http://localhost:4200`.

---

## Banco de dados

As migrations Flyway criam automaticamente todas as tabelas na primeira execução:

```
V1 → usuarios
V2 → loja (seed: 'Minha Loja')
V3 → produtos
V4 → clientes
V5 → vendas + itens_venda + movimentos_estoque
V6 → pagamentos
V7 → caixa + movimentos_caixa
V8 → usuário admin (senha: admin123)
```

---

## Endpoints principais

```
POST /auth/login                     → Autenticação (público)
GET  /api/produtos?busca=X           → Listagem com filtro
GET  /api/vendas?status=ABERTA       → Filtro por status
POST /api/vendas/{id}/itens          → Adiciona item (decrementa estoque)
POST /api/caixa                      → Abre caixa
PUT  /api/caixa/{id}/fechar          → Fecha caixa
GET  /api/financeiro/resumo?mes=&ano= → Resumo financeiro (ADMIN)
```

---

## Visual

Tema inspirado no design da apresentação original:
- Navbar azul escuro `#0d1b4b` com borda vermelha
- Fundo cinza claro `#f0f0f0`
- Componentes Angular Material
