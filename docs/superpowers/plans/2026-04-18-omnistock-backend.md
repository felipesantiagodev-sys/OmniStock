# OmniStock Backend — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Construir o backend REST do OmniStock com Spring Boot 3.4.5, autenticação JWT, todas as entidades JPA e endpoints para os 10 módulos.

**Architecture:** Monorepo em `OmniStock/backend/`. Controllers REST finos delegam para Services que encapsulam a lógica de negócio. Repositories Spring Data JPA acessam PostgreSQL. JWT stateless via `JwtFilter` no Spring Security filter chain.

**Tech Stack:** Java 17, Spring Boot 3.4.5, Spring Security 6, Spring Data JPA, PostgreSQL, Flyway, jjwt 0.12.x, JUnit 5, MockMvc.

---

## Mapa de Arquivos

```
backend/
├── pom.xml
├── src/main/java/com/projeto/omnistock/
│   ├── OmniStockApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── CorsConfig.java
│   ├── security/
│   │   ├── JwtUtil.java
│   │   ├── JwtFilter.java
│   │   └── UserDetailsServiceImpl.java
│   ├── model/
│   │   ├── Usuario.java
│   │   ├── Loja.java
│   │   ├── Produto.java
│   │   ├── Cliente.java
│   │   ├── Venda.java
│   │   ├── ItemVenda.java
│   │   ├── Pagamento.java
│   │   ├── Caixa.java
│   │   ├── MovimentoCaixa.java
│   │   └── MovimentoEstoque.java
│   ├── repository/
│   │   ├── UsuarioRepository.java
│   │   ├── LojaRepository.java
│   │   ├── ProdutoRepository.java
│   │   ├── ClienteRepository.java
│   │   ├── VendaRepository.java
│   │   ├── ItemVendaRepository.java
│   │   ├── PagamentoRepository.java
│   │   ├── CaixaRepository.java
│   │   ├── MovimentoCaixaRepository.java
│   │   └── MovimentoEstoqueRepository.java
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   ├── ProdutoDTO.java
│   │   ├── ClienteDTO.java
│   │   ├── VendaDTO.java
│   │   ├── ItemVendaDTO.java
│   │   ├── PagamentoDTO.java
│   │   ├── CaixaDTO.java
│   │   ├── MovimentoCaixaDTO.java
│   │   ├── MovimentoEstoqueDTO.java
│   │   ├── LojaDTO.java
│   │   └── FinanceiroResumoDTO.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── ProdutoService.java
│   │   ├── ClienteService.java
│   │   ├── VendaService.java
│   │   ├── CaixaService.java
│   │   ├── EstoqueService.java
│   │   ├── FinanceiroService.java
│   │   ├── LivroCaixaService.java
│   │   ├── LojaService.java
│   │   └── PagamentoService.java
│   └── controller/
│       ├── AuthController.java
│       ├── ProdutoController.java
│       ├── ClienteController.java
│       ├── VendaController.java
│       ├── CaixaController.java
│       ├── EstoqueController.java
│       ├── FinanceiroController.java
│       ├── LivroCaixaController.java
│       ├── LojaController.java
│       └── PagamentoController.java
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/
│       ├── V1__create_usuarios.sql
│       ├── V2__create_loja.sql
│       ├── V3__create_produtos.sql
│       ├── V4__create_clientes.sql
│       ├── V5__create_vendas.sql
│       ├── V6__create_pagamentos.sql
│       ├── V7__create_caixa.sql
│       └── V8__insert_admin.sql
└── src/test/java/com/projeto/omnistock/
    ├── security/
    │   └── JwtUtilTest.java
    ├── controller/
    │   ├── AuthControllerTest.java
    │   ├── ProdutoControllerTest.java
    │   ├── ClienteControllerTest.java
    │   ├── VendaControllerTest.java
    │   └── CaixaControllerTest.java
    └── service/
        ├── ProdutoServiceTest.java
        ├── VendaServiceTest.java
        └── CaixaServiceTest.java
```

---

## Task 1: Setup do projeto backend

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/java/com/projeto/omnistock/OmniStockApplication.java`
- Create: `backend/src/main/resources/application.properties`

- [ ] **Step 1: Criar estrutura de diretórios**

```bash
mkdir -p backend/src/main/java/com/projeto/omnistock
mkdir -p backend/src/main/resources/db/migration
mkdir -p backend/src/test/java/com/projeto/omnistock
```

- [ ] **Step 2: Criar `backend/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.4.5</version>
  </parent>
  <groupId>com.projeto</groupId>
  <artifactId>omnistock-backend</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <name>omnistock-backend</name>
  <properties>
    <java.version>17</java.version>
    <jjwt.version>0.12.6</jjwt.version>
  </properties>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
      <groupId>org.postgresql</groupId>
      <artifactId>postgresql</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-database-postgresql</artifactId>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-api</artifactId>
      <version>${jjwt.version}</version>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-impl</artifactId>
      <version>${jjwt.version}</version>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-jackson</artifactId>
      <version>${jjwt.version}</version>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.security</groupId>
      <artifactId>spring-security-test</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>
</project>
```

- [ ] **Step 3: Criar `backend/src/main/java/com/projeto/omnistock/OmniStockApplication.java`**

```java
package com.projeto.omnistock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OmniStockApplication {
    public static void main(String[] args) {
        SpringApplication.run(OmniStockApplication.class, args);
    }
}
```

- [ ] **Step 4: Criar `backend/src/main/resources/application.properties`**

```properties
spring.application.name=omnistock-backend
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/omnistock
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

jwt.secret=omnistock-secret-key-that-is-at-least-256-bits-long-for-hs256
jwt.expiration=86400000
```

- [ ] **Step 5: Criar banco de dados PostgreSQL**

```bash
# No terminal com psql ou pgAdmin, executar:
createdb omnistock
```

- [ ] **Step 6: Verificar que o projeto compila**

```bash
cd backend && ./mvnw compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 7: Commit**

```bash
git add backend/
git commit -m "feat: setup backend Spring Boot project structure"
```

---

## Task 2: Migrations Flyway — Banco de Dados

**Files:**
- Create: `backend/src/main/resources/db/migration/V1__create_usuarios.sql`
- Create: `backend/src/main/resources/db/migration/V2__create_loja.sql`
- Create: `backend/src/main/resources/db/migration/V3__create_produtos.sql`
- Create: `backend/src/main/resources/db/migration/V4__create_clientes.sql`
- Create: `backend/src/main/resources/db/migration/V5__create_vendas.sql`
- Create: `backend/src/main/resources/db/migration/V6__create_pagamentos.sql`
- Create: `backend/src/main/resources/db/migration/V7__create_caixa.sql`
- Create: `backend/src/main/resources/db/migration/V8__insert_admin.sql`

- [ ] **Step 1: Criar `V1__create_usuarios.sql`**

```sql
CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL CHECK (perfil IN ('ADMIN', 'VENDEDOR'))
);
```

- [ ] **Step 2: Criar `V2__create_loja.sql`**

```sql
CREATE TABLE loja (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(200) NOT NULL,
    cnpj VARCHAR(20),
    endereco VARCHAR(300),
    telefone VARCHAR(20)
);
INSERT INTO loja (nome) VALUES ('Minha Loja');
```

- [ ] **Step 3: Criar `V3__create_produtos.sql`**

```sql
CREATE TABLE produtos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(200) NOT NULL,
    codigo VARCHAR(50) UNIQUE,
    preco_custo NUMERIC(10,2) NOT NULL DEFAULT 0,
    preco_venda NUMERIC(10,2) NOT NULL DEFAULT 0,
    estoque_atual INTEGER NOT NULL DEFAULT 0,
    estoque_minimo INTEGER NOT NULL DEFAULT 0
);
```

- [ ] **Step 4: Criar `V4__create_clientes.sql`**

```sql
CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(200) NOT NULL,
    cpf VARCHAR(14),
    telefone VARCHAR(20),
    email VARCHAR(100)
);
```

- [ ] **Step 5: Criar `V5__create_vendas.sql`**

```sql
CREATE TABLE vendas (
    id BIGSERIAL PRIMARY KEY,
    data TIMESTAMP NOT NULL DEFAULT NOW(),
    vendedor_id BIGINT REFERENCES usuarios(id),
    cliente_id BIGINT REFERENCES clientes(id),
    status VARCHAR(20) NOT NULL DEFAULT 'ABERTA' CHECK (status IN ('ABERTA','CANCELADA','CONCLUIDA')),
    total NUMERIC(10,2) NOT NULL DEFAULT 0,
    lucro_bruto NUMERIC(10,2) NOT NULL DEFAULT 0
);

CREATE TABLE itens_venda (
    id BIGSERIAL PRIMARY KEY,
    venda_id BIGINT NOT NULL REFERENCES vendas(id),
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    quantidade INTEGER NOT NULL,
    preco_unitario NUMERIC(10,2) NOT NULL
);

CREATE TABLE movimentos_estoque (
    id BIGSERIAL PRIMARY KEY,
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('ENTRADA','SAIDA')),
    quantidade INTEGER NOT NULL,
    data TIMESTAMP NOT NULL DEFAULT NOW()
);
```

- [ ] **Step 6: Criar `V6__create_pagamentos.sql`**

```sql
CREATE TABLE pagamentos (
    id BIGSERIAL PRIMARY KEY,
    venda_id BIGINT NOT NULL REFERENCES vendas(id),
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('PIX','DINHEIRO','CREDITO','DEBITO')),
    valor NUMERIC(10,2) NOT NULL,
    parcelas INTEGER NOT NULL DEFAULT 1
);
```

- [ ] **Step 7: Criar `V7__create_caixa.sql`**

```sql
CREATE TABLE caixa (
    id BIGSERIAL PRIMARY KEY,
    abertura TIMESTAMP NOT NULL DEFAULT NOW(),
    fechamento TIMESTAMP,
    operador_id BIGINT REFERENCES usuarios(id),
    valor_inicial NUMERIC(10,2) NOT NULL DEFAULT 0,
    valor_final NUMERIC(10,2)
);

CREATE TABLE movimentos_caixa (
    id BIGSERIAL PRIMARY KEY,
    caixa_id BIGINT NOT NULL REFERENCES caixa(id),
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('VENDA','SANGRIA','ESTORNO')),
    valor NUMERIC(10,2) NOT NULL,
    data TIMESTAMP NOT NULL DEFAULT NOW()
);
```

- [ ] **Step 8: Criar `V8__insert_admin.sql`**

```sql
-- Senha: admin123 (BCrypt hash)
INSERT INTO usuarios (login, senha, perfil)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');
```

- [ ] **Step 9: Subir o app e verificar que as migrations rodam**

```bash
cd backend && ./mvnw spring-boot:run
```
Expected: No console, logs do Flyway mostrando `Successfully applied 8 migrations`.

- [ ] **Step 10: Parar o app (Ctrl+C) e commit**

```bash
git add backend/src/main/resources/db/
git commit -m "feat: add Flyway migrations for all entities"
```

---

## Task 3: Modelos JPA

**Files:**
- Create: `backend/src/main/java/com/projeto/omnistock/model/` (10 arquivos)

- [ ] **Step 1: Criar enum `Perfil.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/Perfil.java
package com.projeto.omnistock.model;

public enum Perfil { ADMIN, VENDEDOR }
```

- [ ] **Step 2: Criar `Usuario.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/Usuario.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String login;
    @Column(nullable = false)
    private String senha;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Perfil perfil;

    public Long getId() { return id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
}
```

- [ ] **Step 3: Criar `Loja.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/Loja.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;

@Entity
@Table(name = "loja")
public class Loja {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String cnpj;
    private String endereco;
    private String telefone;

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
}
```

- [ ] **Step 4: Criar `Produto.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/Produto.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
public class Produto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    private String codigo;
    @Column(name = "preco_custo", nullable = false)
    private BigDecimal precoCusto = BigDecimal.ZERO;
    @Column(name = "preco_venda", nullable = false)
    private BigDecimal precoVenda = BigDecimal.ZERO;
    @Column(name = "estoque_atual", nullable = false)
    private Integer estoqueAtual = 0;
    @Column(name = "estoque_minimo", nullable = false)
    private Integer estoqueMinimo = 0;

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public BigDecimal getPrecoCusto() { return precoCusto; }
    public void setPrecoCusto(BigDecimal precoCusto) { this.precoCusto = precoCusto; }
    public BigDecimal getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(BigDecimal precoVenda) { this.precoVenda = precoVenda; }
    public Integer getEstoqueAtual() { return estoqueAtual; }
    public void setEstoqueAtual(Integer estoqueAtual) { this.estoqueAtual = estoqueAtual; }
    public Integer getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(Integer estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
}
```

- [ ] **Step 5: Criar `Cliente.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/Cliente.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    private String cpf;
    private String telefone;
    private String email;

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

- [ ] **Step 6: Criar enum `StatusVenda.java` e `Venda.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/StatusVenda.java
package com.projeto.omnistock.model;
public enum StatusVenda { ABERTA, CANCELADA, CONCLUIDA }
```

```java
// backend/src/main/java/com/projeto/omnistock/model/Venda.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vendas")
public class Venda {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime data = LocalDateTime.now();
    @ManyToOne
    @JoinColumn(name = "vendedor_id")
    private Usuario vendedor;
    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusVenda status = StatusVenda.ABERTA;
    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;
    @Column(name = "lucro_bruto", nullable = false)
    private BigDecimal lucroBruto = BigDecimal.ZERO;

    public Long getId() { return id; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public Usuario getVendedor() { return vendedor; }
    public void setVendedor(Usuario vendedor) { this.vendedor = vendedor; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public StatusVenda getStatus() { return status; }
    public void setStatus(StatusVenda status) { this.status = status; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getLucroBruto() { return lucroBruto; }
    public void setLucroBruto(BigDecimal lucroBruto) { this.lucroBruto = lucroBruto; }
}
```

- [ ] **Step 7: Criar `ItemVenda.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/ItemVenda.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "itens_venda")
public class ItemVenda {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "venda_id", nullable = false)
    private Venda venda;
    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;
    @Column(nullable = false)
    private Integer quantidade;
    @Column(name = "preco_unitario", nullable = false)
    private BigDecimal precoUnitario;

    public Long getId() { return id; }
    public Venda getVenda() { return venda; }
    public void setVenda(Venda venda) { this.venda = venda; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }
}
```

- [ ] **Step 8: Criar enum `TipoPagamento.java` e `Pagamento.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/TipoPagamento.java
package com.projeto.omnistock.model;
public enum TipoPagamento { PIX, DINHEIRO, CREDITO, DEBITO }
```

```java
// backend/src/main/java/com/projeto/omnistock/model/Pagamento.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "pagamentos")
public class Pagamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "venda_id", nullable = false)
    private Venda venda;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPagamento tipo;
    @Column(nullable = false)
    private BigDecimal valor;
    @Column(nullable = false)
    private Integer parcelas = 1;

    public Long getId() { return id; }
    public Venda getVenda() { return venda; }
    public void setVenda(Venda venda) { this.venda = venda; }
    public TipoPagamento getTipo() { return tipo; }
    public void setTipo(TipoPagamento tipo) { this.tipo = tipo; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public Integer getParcelas() { return parcelas; }
    public void setParcelas(Integer parcelas) { this.parcelas = parcelas; }
}
```

- [ ] **Step 9: Criar `Caixa.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/Caixa.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "caixa")
public class Caixa {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime abertura = LocalDateTime.now();
    private LocalDateTime fechamento;
    @ManyToOne
    @JoinColumn(name = "operador_id")
    private Usuario operador;
    @Column(name = "valor_inicial", nullable = false)
    private BigDecimal valorInicial = BigDecimal.ZERO;
    @Column(name = "valor_final")
    private BigDecimal valorFinal;

    public Long getId() { return id; }
    public LocalDateTime getAbertura() { return abertura; }
    public void setAbertura(LocalDateTime abertura) { this.abertura = abertura; }
    public LocalDateTime getFechamento() { return fechamento; }
    public void setFechamento(LocalDateTime fechamento) { this.fechamento = fechamento; }
    public Usuario getOperador() { return operador; }
    public void setOperador(Usuario operador) { this.operador = operador; }
    public BigDecimal getValorInicial() { return valorInicial; }
    public void setValorInicial(BigDecimal valorInicial) { this.valorInicial = valorInicial; }
    public BigDecimal getValorFinal() { return valorFinal; }
    public void setValorFinal(BigDecimal valorFinal) { this.valorFinal = valorFinal; }
}
```

- [ ] **Step 10: Criar enum `TipoMovimentoCaixa.java` e `MovimentoCaixa.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/TipoMovimentoCaixa.java
package com.projeto.omnistock.model;
public enum TipoMovimentoCaixa { VENDA, SANGRIA, ESTORNO }
```

```java
// backend/src/main/java/com/projeto/omnistock/model/MovimentoCaixa.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentos_caixa")
public class MovimentoCaixa {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "caixa_id", nullable = false)
    private Caixa caixa;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimentoCaixa tipo;
    @Column(nullable = false)
    private BigDecimal valor;
    @Column(nullable = false)
    private LocalDateTime data = LocalDateTime.now();

    public Long getId() { return id; }
    public Caixa getCaixa() { return caixa; }
    public void setCaixa(Caixa caixa) { this.caixa = caixa; }
    public TipoMovimentoCaixa getTipo() { return tipo; }
    public void setTipo(TipoMovimentoCaixa tipo) { this.tipo = tipo; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
}
```

- [ ] **Step 11: Criar enum `TipoMovimentoEstoque.java` e `MovimentoEstoque.java`**

```java
// backend/src/main/java/com/projeto/omnistock/model/TipoMovimentoEstoque.java
package com.projeto.omnistock.model;
public enum TipoMovimentoEstoque { ENTRADA, SAIDA }
```

```java
// backend/src/main/java/com/projeto/omnistock/model/MovimentoEstoque.java
package com.projeto.omnistock.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentos_estoque")
public class MovimentoEstoque {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimentoEstoque tipo;
    @Column(nullable = false)
    private Integer quantidade;
    @Column(nullable = false)
    private LocalDateTime data = LocalDateTime.now();

    public Long getId() { return id; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public TipoMovimentoEstoque getTipo() { return tipo; }
    public void setTipo(TipoMovimentoEstoque tipo) { this.tipo = tipo; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
}
```

- [ ] **Step 12: Compilar e verificar**

```bash
cd backend && ./mvnw compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 13: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/model/
git commit -m "feat: add JPA entity models"
```

---

## Task 4: Repositories

**Files:**
- Create: `backend/src/main/java/com/projeto/omnistock/repository/` (10 arquivos)

- [ ] **Step 1: Criar todos os repositories**

```java
// UsuarioRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
}
```

```java
// LojaRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Loja;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LojaRepository extends JpaRepository<Loja, Long> {}
```

```java
// ProdutoRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByNomeContainingIgnoreCase(String nome);
}
```

```java
// ClienteRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByNomeContainingIgnoreCase(String nome);
}
```

```java
// VendaRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.StatusVenda;
import com.projeto.omnistock.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByStatus(StatusVenda status);
    List<Venda> findByDataBetween(LocalDateTime inicio, LocalDateTime fim);
}
```

```java
// ItemVendaRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.ItemVenda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ItemVendaRepository extends JpaRepository<ItemVenda, Long> {
    List<ItemVenda> findByVendaId(Long vendaId);
}
```

```java
// PagamentoRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Pagamento;
import com.projeto.omnistock.model.TipoPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    List<Pagamento> findByVendaId(Long vendaId);
    List<Pagamento> findByTipo(TipoPagamento tipo);
}
```

```java
// CaixaRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.Caixa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CaixaRepository extends JpaRepository<Caixa, Long> {
    Optional<Caixa> findTopByFechamentoIsNullOrderByAberturaDesc();
}
```

```java
// MovimentoCaixaRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.MovimentoCaixa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MovimentoCaixaRepository extends JpaRepository<MovimentoCaixa, Long> {
    List<MovimentoCaixa> findByCaixaId(Long caixaId);
}
```

```java
// MovimentoEstoqueRepository.java
package com.projeto.omnistock.repository;
import com.projeto.omnistock.model.MovimentoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MovimentoEstoqueRepository extends JpaRepository<MovimentoEstoque, Long> {
    List<MovimentoEstoque> findByProdutoId(Long produtoId);
}
```

- [ ] **Step 2: Compilar**

```bash
cd backend && ./mvnw compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/repository/
git commit -m "feat: add Spring Data JPA repositories"
```

---

## Task 5: Segurança JWT

**Files:**
- Create: `backend/src/main/java/com/projeto/omnistock/security/JwtUtil.java`
- Create: `backend/src/main/java/com/projeto/omnistock/security/JwtFilter.java`
- Create: `backend/src/main/java/com/projeto/omnistock/security/UserDetailsServiceImpl.java`
- Create: `backend/src/main/java/com/projeto/omnistock/config/SecurityConfig.java`
- Create: `backend/src/main/java/com/projeto/omnistock/config/CorsConfig.java`
- Test: `backend/src/test/java/com/projeto/omnistock/security/JwtUtilTest.java`

- [ ] **Step 1: Escrever o teste para JwtUtil (falha esperada)**

```java
// backend/src/test/java/com/projeto/omnistock/security/JwtUtilTest.java
package com.projeto.omnistock.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil(
        "omnistock-secret-key-that-is-at-least-256-bits-long-for-hs256",
        86400000L
    );

    @Test
    void generateToken_thenExtractUsername_shouldMatch() {
        String token = jwtUtil.generateToken("admin");
        assertEquals("admin", jwtUtil.extractUsername(token));
    }

    @Test
    void validateToken_withValidToken_shouldReturnTrue() {
        String token = jwtUtil.generateToken("admin");
        assertTrue(jwtUtil.validateToken(token, "admin"));
    }

    @Test
    void validateToken_withWrongUsername_shouldReturnFalse() {
        String token = jwtUtil.generateToken("admin");
        assertFalse(jwtUtil.validateToken(token, "outro"));
    }
}
```

- [ ] **Step 2: Rodar o teste para confirmar falha**

```bash
cd backend && ./mvnw test -Dtest=JwtUtilTest
```
Expected: FAIL — `JwtUtil` não existe ainda.

- [ ] **Step 3: Criar `JwtUtil.java`**

```java
// backend/src/main/java/com/projeto/omnistock/security/JwtUtil.java
package com.projeto.omnistock.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expiration;

    public JwtUtil(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.expiration}") long expiration
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generateToken(String username) {
        return Jwts.builder()
            .subject(username)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(key)
            .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).getPayload().getSubject();
    }

    public boolean validateToken(String token, String username) {
        try {
            return extractUsername(token).equals(username) && !isExpired(token);
        } catch (JwtException e) {
            return false;
        }
    }

    private boolean isExpired(String token) {
        return Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).getPayload().getExpiration().before(new Date());
    }
}
```

- [ ] **Step 4: Rodar o teste para confirmar que passa**

```bash
cd backend && ./mvnw test -Dtest=JwtUtilTest
```
Expected: `Tests run: 3, Failures: 0, Errors: 0`

- [ ] **Step 5: Criar `UserDetailsServiceImpl.java`**

```java
// backend/src/main/java/com/projeto/omnistock/security/UserDetailsServiceImpl.java
package com.projeto.omnistock.security;

import com.projeto.omnistock.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UserDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var usuario = usuarioRepository.findByLogin(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username));
        return new User(
            usuario.getLogin(),
            usuario.getSenha(),
            List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name()))
        );
    }
}
```

- [ ] **Step 6: Criar `JwtFilter.java`**

```java
// backend/src/main/java/com/projeto/omnistock/security/JwtFilter.java
package com.projeto.omnistock.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            String username = jwtUtil.extractUsername(token);
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                var userDetails = userDetailsService.loadUserByUsername(username);
                if (jwtUtil.validateToken(token, userDetails.getUsername())) {
                    var auth = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
```

- [ ] **Step 7: Criar `SecurityConfig.java`**

```java
// backend/src/main/java/com/projeto/omnistock/config/SecurityConfig.java
package com.projeto.omnistock.config;

import com.projeto.omnistock.security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
```

- [ ] **Step 8: Criar `CorsConfig.java`**

```java
// backend/src/main/java/com/projeto/omnistock/config/CorsConfig.java
package com.projeto.omnistock.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.*;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        var source = new UrlBasedCorsConfigurationSource();
        var config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
```

- [ ] **Step 9: Compilar**

```bash
cd backend && ./mvnw compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 10: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/security/ \
        backend/src/main/java/com/projeto/omnistock/config/ \
        backend/src/test/java/com/projeto/omnistock/security/
git commit -m "feat: add JWT security (JwtUtil, JwtFilter, SecurityConfig, CORS)"
```

---

## Task 6: DTOs e AuthController

**Files:**
- Create: `backend/src/main/java/com/projeto/omnistock/dto/LoginRequest.java`
- Create: `backend/src/main/java/com/projeto/omnistock/dto/LoginResponse.java`
- Create: `backend/src/main/java/com/projeto/omnistock/service/AuthService.java`
- Create: `backend/src/main/java/com/projeto/omnistock/controller/AuthController.java`
- Test: `backend/src/test/java/com/projeto/omnistock/controller/AuthControllerTest.java`

- [ ] **Step 1: Criar DTOs de autenticação**

```java
// backend/src/main/java/com/projeto/omnistock/dto/LoginRequest.java
package com.projeto.omnistock.dto;
public record LoginRequest(String login, String senha) {}
```

```java
// backend/src/main/java/com/projeto/omnistock/dto/LoginResponse.java
package com.projeto.omnistock.dto;
public record LoginResponse(String token, long expiresIn, String perfil) {}
```

- [ ] **Step 2: Criar `AuthService.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/AuthService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.LoginRequest;
import com.projeto.omnistock.dto.LoginResponse;
import com.projeto.omnistock.repository.UsuarioRepository;
import com.projeto.omnistock.security.JwtUtil;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    public AuthService(AuthenticationManager authManager, JwtUtil jwtUtil,
                       UsuarioRepository usuarioRepository) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication auth = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.login(), request.senha())
        );
        String token = jwtUtil.generateToken(auth.getName());
        var usuario = usuarioRepository.findByLogin(auth.getName()).orElseThrow();
        return new LoginResponse(token, 86400000L, usuario.getPerfil().name());
    }
}
```

- [ ] **Step 3: Criar `AuthController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/controller/AuthController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.LoginRequest;
import com.projeto.omnistock.dto.LoginResponse;
import com.projeto.omnistock.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
```

- [ ] **Step 4: Escrever teste de integração para /auth/login**

```java
// backend/src/test/java/com/projeto/omnistock/controller/AuthControllerTest.java
package com.projeto.omnistock.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void login_withValidCredentials_returns200WithToken() throws Exception {
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"admin\",\"senha\":\"admin123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.perfil").value("ADMIN"));
    }

    @Test
    void login_withInvalidCredentials_returns401() throws Exception {
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"admin\",\"senha\":\"errado\"}"))
            .andExpect(status().isUnauthorized());
    }
}
```

- [ ] **Step 5: Criar `application-test.properties`**

```properties
# backend/src/test/resources/application-test.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/omnistock_test
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.flyway.enabled=true
spring.flyway.clean-on-validation-error=true
jwt.secret=omnistock-secret-key-that-is-at-least-256-bits-long-for-hs256
jwt.expiration=86400000
```

- [ ] **Step 6: Criar banco de testes**

```bash
createdb omnistock_test
```

- [ ] **Step 7: Rodar os testes**

```bash
cd backend && ./mvnw test -Dtest=AuthControllerTest
```
Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 8: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/dto/ \
        backend/src/main/java/com/projeto/omnistock/service/AuthService.java \
        backend/src/main/java/com/projeto/omnistock/controller/AuthController.java \
        backend/src/test/
git commit -m "feat: add auth endpoint POST /auth/login with JWT"
```

---

## Task 7: CRUD Produtos

**Files:**
- Create: `backend/src/main/java/com/projeto/omnistock/dto/ProdutoDTO.java`
- Create: `backend/src/main/java/com/projeto/omnistock/service/ProdutoService.java`
- Create: `backend/src/main/java/com/projeto/omnistock/controller/ProdutoController.java`
- Test: `backend/src/test/java/com/projeto/omnistock/controller/ProdutoControllerTest.java`

- [ ] **Step 1: Criar `ProdutoDTO.java`**

```java
// backend/src/main/java/com/projeto/omnistock/dto/ProdutoDTO.java
package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record ProdutoDTO(Long id, String nome, String codigo,
                         BigDecimal precoCusto, BigDecimal precoVenda,
                         Integer estoqueAtual, Integer estoqueMinimo) {}
```

- [ ] **Step 2: Criar `ProdutoService.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/ProdutoService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.ProdutoDTO;
import com.projeto.omnistock.model.Produto;
import com.projeto.omnistock.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<ProdutoDTO> listar(String busca) {
        List<Produto> produtos = (busca != null && !busca.isBlank())
            ? repository.findByNomeContainingIgnoreCase(busca)
            : repository.findAll();
        return produtos.stream().map(this::toDTO).toList();
    }

    public ProdutoDTO buscarPorId(Long id) {
        return repository.findById(id).map(this::toDTO)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
    }

    public ProdutoDTO criar(ProdutoDTO dto) {
        var produto = new Produto();
        aplicarDTO(produto, dto);
        return toDTO(repository.save(produto));
    }

    public ProdutoDTO atualizar(Long id, ProdutoDTO dto) {
        var produto = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
        aplicarDTO(produto, dto);
        return toDTO(repository.save(produto));
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    private void aplicarDTO(Produto p, ProdutoDTO dto) {
        p.setNome(dto.nome());
        p.setCodigo(dto.codigo());
        p.setPrecoCusto(dto.precoCusto());
        p.setPrecoVenda(dto.precoVenda());
        p.setEstoqueAtual(dto.estoqueAtual() != null ? dto.estoqueAtual() : 0);
        p.setEstoqueMinimo(dto.estoqueMinimo() != null ? dto.estoqueMinimo() : 0);
    }

    private ProdutoDTO toDTO(Produto p) {
        return new ProdutoDTO(p.getId(), p.getNome(), p.getCodigo(),
            p.getPrecoCusto(), p.getPrecoVenda(), p.getEstoqueAtual(), p.getEstoqueMinimo());
    }
}
```

- [ ] **Step 3: Criar `ProdutoController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/controller/ProdutoController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.ProdutoDTO;
import com.projeto.omnistock.service.ProdutoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProdutoDTO> listar(@RequestParam(required = false) String busca) {
        return service.listar(busca);
    }

    @GetMapping("/{id}")
    public ProdutoDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<ProdutoDTO> criar(@RequestBody ProdutoDTO dto) {
        return ResponseEntity.status(201).body(service.criar(dto));
    }

    @PutMapping("/{id}")
    public ProdutoDTO atualizar(@PathVariable Long id, @RequestBody ProdutoDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
```

- [ ] **Step 4: Escrever teste**

```java
// backend/src/test/java/com/projeto/omnistock/controller/ProdutoControllerTest.java
package com.projeto.omnistock.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProdutoControllerTest {

    @Autowired MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "ADMIN")
    void criarProduto_returns201() throws Exception {
        mockMvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nome":"Caneta","codigo":"C001",
                     "precoCusto":1.50,"precoVenda":3.00,
                     "estoqueAtual":100,"estoqueMinimo":10}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nome").value("Caneta"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarProdutos_returns200() throws Exception {
        mockMvc.perform(get("/api/produtos"))
            .andExpect(status().isOk());
    }

    @Test
    void listarProdutos_semToken_returns403() throws Exception {
        mockMvc.perform(get("/api/produtos"))
            .andExpect(status().isForbidden());
    }
}
```

- [ ] **Step 5: Rodar testes**

```bash
cd backend && ./mvnw test -Dtest=ProdutoControllerTest
```
Expected: `Tests run: 3, Failures: 0, Errors: 0`

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/dto/ProdutoDTO.java \
        backend/src/main/java/com/projeto/omnistock/service/ProdutoService.java \
        backend/src/main/java/com/projeto/omnistock/controller/ProdutoController.java \
        backend/src/test/java/com/projeto/omnistock/controller/ProdutoControllerTest.java
git commit -m "feat: add CRUD /api/produtos"
```

---

## Task 8: CRUD Clientes

**Files:**
- Create: `backend/src/main/java/com/projeto/omnistock/dto/ClienteDTO.java`
- Create: `backend/src/main/java/com/projeto/omnistock/service/ClienteService.java`
- Create: `backend/src/main/java/com/projeto/omnistock/controller/ClienteController.java`
- Test: `backend/src/test/java/com/projeto/omnistock/controller/ClienteControllerTest.java`

- [ ] **Step 1: Criar `ClienteDTO.java`**

```java
// backend/src/main/java/com/projeto/omnistock/dto/ClienteDTO.java
package com.projeto.omnistock.dto;
public record ClienteDTO(Long id, String nome, String cpf, String telefone, String email) {}
```

- [ ] **Step 2: Criar `ClienteService.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/ClienteService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.ClienteDTO;
import com.projeto.omnistock.model.Cliente;
import com.projeto.omnistock.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<ClienteDTO> listar(String busca) {
        List<Cliente> clientes = (busca != null && !busca.isBlank())
            ? repository.findByNomeContainingIgnoreCase(busca)
            : repository.findAll();
        return clientes.stream().map(this::toDTO).toList();
    }

    public ClienteDTO buscarPorId(Long id) {
        return repository.findById(id).map(this::toDTO)
            .orElseThrow(() -> new RuntimeException("Cliente não encontrado: " + id));
    }

    public ClienteDTO criar(ClienteDTO dto) {
        var c = new Cliente();
        aplicarDTO(c, dto);
        return toDTO(repository.save(c));
    }

    public ClienteDTO atualizar(Long id, ClienteDTO dto) {
        var c = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Cliente não encontrado: " + id));
        aplicarDTO(c, dto);
        return toDTO(repository.save(c));
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    private void aplicarDTO(Cliente c, ClienteDTO dto) {
        c.setNome(dto.nome());
        c.setCpf(dto.cpf());
        c.setTelefone(dto.telefone());
        c.setEmail(dto.email());
    }

    private ClienteDTO toDTO(Cliente c) {
        return new ClienteDTO(c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail());
    }
}
```

- [ ] **Step 3: Criar `ClienteController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/controller/ClienteController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.ClienteDTO;
import com.projeto.omnistock.service.ClienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClienteDTO> listar(@RequestParam(required = false) String busca) {
        return service.listar(busca);
    }

    @GetMapping("/{id}")
    public ClienteDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> criar(@RequestBody ClienteDTO dto) {
        return ResponseEntity.status(201).body(service.criar(dto));
    }

    @PutMapping("/{id}")
    public ClienteDTO atualizar(@PathVariable Long id, @RequestBody ClienteDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
```

- [ ] **Step 4: Escrever e rodar teste**

```java
// backend/src/test/java/com/projeto/omnistock/controller/ClienteControllerTest.java
package com.projeto.omnistock.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClienteControllerTest {

    @Autowired MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "ADMIN")
    void criarCliente_returns201() throws Exception {
        mockMvc.perform(post("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"João\",\"cpf\":\"123.456.789-00\",\"telefone\":\"11999999999\",\"email\":\"joao@email.com\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nome").value("João"));
    }

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void listarClientes_comoVendedor_returns200() throws Exception {
        mockMvc.perform(get("/api/clientes"))
            .andExpect(status().isOk());
    }
}
```

```bash
cd backend && ./mvnw test -Dtest=ClienteControllerTest
```
Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/dto/ClienteDTO.java \
        backend/src/main/java/com/projeto/omnistock/service/ClienteService.java \
        backend/src/main/java/com/projeto/omnistock/controller/ClienteController.java \
        backend/src/test/java/com/projeto/omnistock/controller/ClienteControllerTest.java
git commit -m "feat: add CRUD /api/clientes"
```

---

## Task 9: Vendas e Itens de Venda

**Files:**
- Create: `backend/src/main/java/com/projeto/omnistock/dto/VendaDTO.java`
- Create: `backend/src/main/java/com/projeto/omnistock/dto/ItemVendaDTO.java`
- Create: `backend/src/main/java/com/projeto/omnistock/service/VendaService.java`
- Create: `backend/src/main/java/com/projeto/omnistock/controller/VendaController.java`
- Test: `backend/src/test/java/com/projeto/omnistock/controller/VendaControllerTest.java`

- [ ] **Step 1: Criar DTOs**

```java
// backend/src/main/java/com/projeto/omnistock/dto/ItemVendaDTO.java
package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record ItemVendaDTO(Long id, Long produtoId, String produtoNome,
                           Integer quantidade, BigDecimal precoUnitario) {}
```

```java
// backend/src/main/java/com/projeto/omnistock/dto/VendaDTO.java
package com.projeto.omnistock.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record VendaDTO(Long id, LocalDateTime data, String vendedorLogin,
                       Long clienteId, String clienteNome, String status,
                       BigDecimal total, BigDecimal lucroBruto) {}
```

- [ ] **Step 2: Criar `VendaService.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/VendaService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.ItemVendaDTO;
import com.projeto.omnistock.dto.VendaDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ItemVendaRepository itemVendaRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final MovimentoEstoqueRepository movimentoEstoqueRepository;

    public VendaService(VendaRepository vendaRepository,
                        ItemVendaRepository itemVendaRepository,
                        ProdutoRepository produtoRepository,
                        UsuarioRepository usuarioRepository,
                        ClienteRepository clienteRepository,
                        MovimentoEstoqueRepository movimentoEstoqueRepository) {
        this.vendaRepository = vendaRepository;
        this.itemVendaRepository = itemVendaRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.movimentoEstoqueRepository = movimentoEstoqueRepository;
    }

    public List<VendaDTO> listar(String status) {
        List<Venda> vendas = (status != null && !status.isBlank())
            ? vendaRepository.findByStatus(StatusVenda.valueOf(status.toUpperCase()))
            : vendaRepository.findAll();
        return vendas.stream().map(this::toDTO).toList();
    }

    public VendaDTO buscarPorId(Long id) {
        return vendaRepository.findById(id).map(this::toDTO)
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + id));
    }

    public VendaDTO criar(VendaDTO dto) {
        var venda = new Venda();
        if (dto.vendedorLogin() != null)
            venda.setVendedor(usuarioRepository.findByLogin(dto.vendedorLogin()).orElse(null));
        if (dto.clienteId() != null)
            venda.setCliente(clienteRepository.findById(dto.clienteId()).orElse(null));
        venda.setStatus(dto.status() != null ? StatusVenda.valueOf(dto.status()) : StatusVenda.ABERTA);
        venda.setTotal(dto.total() != null ? dto.total() : BigDecimal.ZERO);
        venda.setLucroBruto(dto.lucroBruto() != null ? dto.lucroBruto() : BigDecimal.ZERO);
        return toDTO(vendaRepository.save(venda));
    }

    public VendaDTO cancelar(Long id) {
        var venda = vendaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + id));
        venda.setStatus(StatusVenda.CANCELADA);
        return toDTO(vendaRepository.save(venda));
    }

    public List<ItemVendaDTO> listarItens(Long vendaId) {
        return itemVendaRepository.findByVendaId(vendaId).stream()
            .map(i -> new ItemVendaDTO(i.getId(), i.getProduto().getId(),
                i.getProduto().getNome(), i.getQuantidade(), i.getPrecoUnitario()))
            .toList();
    }

    public ItemVendaDTO adicionarItem(Long vendaId, ItemVendaDTO dto) {
        var venda = vendaRepository.findById(vendaId)
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + vendaId));
        var produto = produtoRepository.findById(dto.produtoId())
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + dto.produtoId()));
        var item = new ItemVenda();
        item.setVenda(venda);
        item.setProduto(produto);
        item.setQuantidade(dto.quantidade());
        item.setPrecoUnitario(dto.precoUnitario());
        produto.setEstoqueAtual(produto.getEstoqueAtual() - dto.quantidade());
        produtoRepository.save(produto);
        var mov = new MovimentoEstoque();
        mov.setProduto(produto);
        mov.setTipo(TipoMovimentoEstoque.SAIDA);
        mov.setQuantidade(dto.quantidade());
        movimentoEstoqueRepository.save(mov);
        var saved = itemVendaRepository.save(item);
        return new ItemVendaDTO(saved.getId(), produto.getId(), produto.getNome(),
            saved.getQuantidade(), saved.getPrecoUnitario());
    }

    private VendaDTO toDTO(Venda v) {
        return new VendaDTO(v.getId(), v.getData(),
            v.getVendedor() != null ? v.getVendedor().getLogin() : null,
            v.getCliente() != null ? v.getCliente().getId() : null,
            v.getCliente() != null ? v.getCliente().getNome() : null,
            v.getStatus().name(), v.getTotal(), v.getLucroBruto());
    }
}
```

- [ ] **Step 3: Criar `VendaController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/controller/VendaController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.ItemVendaDTO;
import com.projeto.omnistock.dto.VendaDTO;
import com.projeto.omnistock.service.VendaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService service;

    public VendaController(VendaService service) {
        this.service = service;
    }

    @GetMapping
    public List<VendaDTO> listar(@RequestParam(required = false) String status) {
        return service.listar(status);
    }

    @GetMapping("/{id}")
    public VendaDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<VendaDTO> criar(@RequestBody VendaDTO dto) {
        return ResponseEntity.status(201).body(service.criar(dto));
    }

    @PutMapping("/{id}/cancelar")
    public VendaDTO cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @GetMapping("/{id}/itens")
    public List<ItemVendaDTO> listarItens(@PathVariable Long id) {
        return service.listarItens(id);
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<ItemVendaDTO> adicionarItem(@PathVariable Long id,
                                                       @RequestBody ItemVendaDTO dto) {
        return ResponseEntity.status(201).body(service.adicionarItem(id, dto));
    }
}
```

- [ ] **Step 4: Escrever e rodar teste**

```java
// backend/src/test/java/com/projeto/omnistock/controller/VendaControllerTest.java
package com.projeto.omnistock.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VendaControllerTest {

    @Autowired MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void criarVenda_returns201() throws Exception {
        mockMvc.perform(post("/api/vendas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"ABERTA\",\"total\":0,\"lucroBruto\":0}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ABERTA"));
    }

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void listarVendas_returns200() throws Exception {
        mockMvc.perform(get("/api/vendas"))
            .andExpect(status().isOk());
    }
}
```

```bash
cd backend && ./mvnw test -Dtest=VendaControllerTest
```
Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/dto/VendaDTO.java \
        backend/src/main/java/com/projeto/omnistock/dto/ItemVendaDTO.java \
        backend/src/main/java/com/projeto/omnistock/service/VendaService.java \
        backend/src/main/java/com/projeto/omnistock/controller/VendaController.java \
        backend/src/test/java/com/projeto/omnistock/controller/VendaControllerTest.java
git commit -m "feat: add /api/vendas and /api/vendas/{id}/itens"
```

---

## Task 10: Caixa, Estoque, Financeiro, Livro Caixa, Loja e Pagamentos

**Files:**
- Create: DTOs para CaixaDTO, MovimentoCaixaDTO, MovimentoEstoqueDTO, LojaDTO, PagamentoDTO, FinanceiroResumoDTO
- Create: Services e Controllers para cada módulo restante

- [ ] **Step 1: Criar DTOs restantes**

```java
// backend/src/main/java/com/projeto/omnistock/dto/CaixaDTO.java
package com.projeto.omnistock.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record CaixaDTO(Long id, LocalDateTime abertura, LocalDateTime fechamento,
                       String operadorLogin, BigDecimal valorInicial, BigDecimal valorFinal) {}
```

```java
// backend/src/main/java/com/projeto/omnistock/dto/MovimentoCaixaDTO.java
package com.projeto.omnistock.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record MovimentoCaixaDTO(Long id, Long caixaId, String tipo, BigDecimal valor, LocalDateTime data) {}
```

```java
// backend/src/main/java/com/projeto/omnistock/dto/MovimentoEstoqueDTO.java
package com.projeto.omnistock.dto;
import java.time.LocalDateTime;
public record MovimentoEstoqueDTO(Long id, Long produtoId, String produtoNome, String tipo, Integer quantidade, LocalDateTime data) {}
```

```java
// backend/src/main/java/com/projeto/omnistock/dto/LojaDTO.java
package com.projeto.omnistock.dto;
public record LojaDTO(Long id, String nome, String cnpj, String endereco, String telefone) {}
```

```java
// backend/src/main/java/com/projeto/omnistock/dto/PagamentoDTO.java
package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record PagamentoDTO(Long id, Long vendaId, String tipo, BigDecimal valor, Integer parcelas) {}
```

```java
// backend/src/main/java/com/projeto/omnistock/dto/FinanceiroResumoDTO.java
package com.projeto.omnistock.dto;
import java.math.BigDecimal;
public record FinanceiroResumoDTO(BigDecimal totalFaturado, BigDecimal totalLucro,
                                   Long totalVendas, BigDecimal ticketMedio) {}
```

- [ ] **Step 2: Criar `CaixaService.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/CaixaService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.CaixaDTO;
import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CaixaService {

    private final CaixaRepository caixaRepository;
    private final MovimentoCaixaRepository movimentoRepository;
    private final UsuarioRepository usuarioRepository;

    public CaixaService(CaixaRepository caixaRepository,
                        MovimentoCaixaRepository movimentoRepository,
                        UsuarioRepository usuarioRepository) {
        this.caixaRepository = caixaRepository;
        this.movimentoRepository = movimentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<CaixaDTO> listar() {
        return caixaRepository.findAll().stream().map(this::toDTO).toList();
    }

    public CaixaDTO abrir(CaixaDTO dto) {
        var caixa = new Caixa();
        if (dto.operadorLogin() != null)
            caixa.setOperador(usuarioRepository.findByLogin(dto.operadorLogin()).orElse(null));
        caixa.setValorInicial(dto.valorInicial() != null ? dto.valorInicial() : BigDecimal.ZERO);
        return toDTO(caixaRepository.save(caixa));
    }

    public CaixaDTO fechar(Long id) {
        var caixa = caixaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Caixa não encontrado: " + id));
        caixa.setFechamento(LocalDateTime.now());
        return toDTO(caixaRepository.save(caixa));
    }

    public List<MovimentoCaixaDTO> listarMovimentos(Long caixaId) {
        return movimentoRepository.findByCaixaId(caixaId).stream()
            .map(m -> new MovimentoCaixaDTO(m.getId(), caixaId,
                m.getTipo().name(), m.getValor(), m.getData()))
            .toList();
    }

    public MovimentoCaixaDTO adicionarMovimento(Long caixaId, MovimentoCaixaDTO dto) {
        var caixa = caixaRepository.findById(caixaId)
            .orElseThrow(() -> new RuntimeException("Caixa não encontrado: " + caixaId));
        var mov = new MovimentoCaixa();
        mov.setCaixa(caixa);
        mov.setTipo(TipoMovimentoCaixa.valueOf(dto.tipo()));
        mov.setValor(dto.valor());
        var saved = movimentoRepository.save(mov);
        return new MovimentoCaixaDTO(saved.getId(), caixaId,
            saved.getTipo().name(), saved.getValor(), saved.getData());
    }

    private CaixaDTO toDTO(Caixa c) {
        return new CaixaDTO(c.getId(), c.getAbertura(), c.getFechamento(),
            c.getOperador() != null ? c.getOperador().getLogin() : null,
            c.getValorInicial(), c.getValorFinal());
    }
}
```

- [ ] **Step 3: Criar `CaixaController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/controller/CaixaController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.CaixaDTO;
import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.service.CaixaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/caixa")
public class CaixaController {

    private final CaixaService service;

    public CaixaController(CaixaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CaixaDTO> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<CaixaDTO> abrir(@RequestBody CaixaDTO dto) {
        return ResponseEntity.status(201).body(service.abrir(dto));
    }

    @PutMapping("/{id}/fechar")
    public CaixaDTO fechar(@PathVariable Long id) {
        return service.fechar(id);
    }

    @GetMapping("/{id}/movimentos")
    public List<MovimentoCaixaDTO> listarMovimentos(@PathVariable Long id) {
        return service.listarMovimentos(id);
    }

    @PostMapping("/{id}/movimentos")
    public ResponseEntity<MovimentoCaixaDTO> adicionarMovimento(
            @PathVariable Long id, @RequestBody MovimentoCaixaDTO dto) {
        return ResponseEntity.status(201).body(service.adicionarMovimento(id, dto));
    }
}
```

- [ ] **Step 4: Criar `EstoqueService.java` e `EstoqueController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/EstoqueService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.MovimentoEstoqueDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstoqueService {

    private final MovimentoEstoqueRepository movimentoRepository;
    private final ProdutoRepository produtoRepository;

    public EstoqueService(MovimentoEstoqueRepository movimentoRepository,
                          ProdutoRepository produtoRepository) {
        this.movimentoRepository = movimentoRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<MovimentoEstoqueDTO> listarMovimentos() {
        return movimentoRepository.findAll().stream()
            .map(m -> new MovimentoEstoqueDTO(m.getId(), m.getProduto().getId(),
                m.getProduto().getNome(), m.getTipo().name(), m.getQuantidade(), m.getData()))
            .toList();
    }

    public MovimentoEstoqueDTO registrarEntrada(MovimentoEstoqueDTO dto) {
        var produto = produtoRepository.findById(dto.produtoId())
            .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + dto.produtoId()));
        produto.setEstoqueAtual(produto.getEstoqueAtual() + dto.quantidade());
        produtoRepository.save(produto);
        var mov = new MovimentoEstoque();
        mov.setProduto(produto);
        mov.setTipo(TipoMovimentoEstoque.ENTRADA);
        mov.setQuantidade(dto.quantidade());
        var saved = movimentoRepository.save(mov);
        return new MovimentoEstoqueDTO(saved.getId(), produto.getId(),
            produto.getNome(), saved.getTipo().name(), saved.getQuantidade(), saved.getData());
    }
}
```

```java
// backend/src/main/java/com/projeto/omnistock/controller/EstoqueController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.MovimentoEstoqueDTO;
import com.projeto.omnistock.service.EstoqueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @GetMapping("/movimentos")
    public List<MovimentoEstoqueDTO> listar() {
        return service.listarMovimentos();
    }

    @PostMapping("/entrada")
    public ResponseEntity<MovimentoEstoqueDTO> entrada(@RequestBody MovimentoEstoqueDTO dto) {
        return ResponseEntity.status(201).body(service.registrarEntrada(dto));
    }
}
```

- [ ] **Step 5: Criar `FinanceiroService.java` e `FinanceiroController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/FinanceiroService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.FinanceiroResumoDTO;
import com.projeto.omnistock.model.StatusVenda;
import com.projeto.omnistock.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FinanceiroService {

    private final VendaRepository vendaRepository;

    public FinanceiroService(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    public FinanceiroResumoDTO resumo(Integer mes, Integer ano) {
        var inicio = LocalDateTime.of(ano, mes, 1, 0, 0);
        var fim = inicio.plusMonths(1);
        var vendas = vendaRepository.findByDataBetween(inicio, fim).stream()
            .filter(v -> v.getStatus() == StatusVenda.CONCLUIDA)
            .toList();
        BigDecimal totalFaturado = vendas.stream()
            .map(v -> v.getTotal()).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalLucro = vendas.stream()
            .map(v -> v.getLucroBruto()).reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalVendas = vendas.size();
        BigDecimal ticketMedio = totalVendas > 0
            ? totalFaturado.divide(BigDecimal.valueOf(totalVendas), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
        return new FinanceiroResumoDTO(totalFaturado, totalLucro, totalVendas, ticketMedio);
    }
}
```

```java
// backend/src/main/java/com/projeto/omnistock/controller/FinanceiroController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.FinanceiroResumoDTO;
import com.projeto.omnistock.service.FinanceiroService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/financeiro")
public class FinanceiroController {

    private final FinanceiroService service;

    public FinanceiroController(FinanceiroService service) {
        this.service = service;
    }

    @GetMapping("/resumo")
    @PreAuthorize("hasRole('ADMIN')")
    public FinanceiroResumoDTO resumo(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getMonthValue()}") int mes,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getYear()}") int ano) {
        return service.resumo(mes, ano);
    }
}
```

- [ ] **Step 6: Criar `LivroCaixaService.java` e `LivroCaixaController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/LivroCaixaService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.repository.MovimentoCaixaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LivroCaixaService {

    private final MovimentoCaixaRepository repository;

    public LivroCaixaService(MovimentoCaixaRepository repository) {
        this.repository = repository;
    }

    public List<MovimentoCaixaDTO> extrato() {
        return repository.findAll().stream()
            .map(m -> new MovimentoCaixaDTO(m.getId(), m.getCaixa().getId(),
                m.getTipo().name(), m.getValor(), m.getData()))
            .toList();
    }
}
```

```java
// backend/src/main/java/com/projeto/omnistock/controller/LivroCaixaController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.MovimentoCaixaDTO;
import com.projeto.omnistock.service.LivroCaixaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/livro-caixa")
public class LivroCaixaController {

    private final LivroCaixaService service;

    public LivroCaixaController(LivroCaixaService service) {
        this.service = service;
    }

    @GetMapping
    public List<MovimentoCaixaDTO> extrato() {
        return service.extrato();
    }
}
```

- [ ] **Step 7: Criar `LojaService.java` e `LojaController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/LojaService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.LojaDTO;
import com.projeto.omnistock.repository.LojaRepository;
import org.springframework.stereotype.Service;

@Service
public class LojaService {

    private final LojaRepository repository;

    public LojaService(LojaRepository repository) {
        this.repository = repository;
    }

    public LojaDTO buscar() {
        var loja = repository.findAll().stream().findFirst()
            .orElseThrow(() -> new RuntimeException("Loja não configurada"));
        return new LojaDTO(loja.getId(), loja.getNome(), loja.getCnpj(),
            loja.getEndereco(), loja.getTelefone());
    }

    public LojaDTO atualizar(LojaDTO dto) {
        var loja = repository.findAll().stream().findFirst()
            .orElseThrow(() -> new RuntimeException("Loja não configurada"));
        loja.setNome(dto.nome());
        loja.setCnpj(dto.cnpj());
        loja.setEndereco(dto.endereco());
        loja.setTelefone(dto.telefone());
        var saved = repository.save(loja);
        return new LojaDTO(saved.getId(), saved.getNome(), saved.getCnpj(),
            saved.getEndereco(), saved.getTelefone());
    }
}
```

```java
// backend/src/main/java/com/projeto/omnistock/controller/LojaController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.LojaDTO;
import com.projeto.omnistock.service.LojaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loja")
public class LojaController {

    private final LojaService service;

    public LojaController(LojaService service) {
        this.service = service;
    }

    @GetMapping
    public LojaDTO buscar() {
        return service.buscar();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public LojaDTO atualizar(@RequestBody LojaDTO dto) {
        return service.atualizar(dto);
    }
}
```

- [ ] **Step 8: Criar `PagamentoService.java` e `PagamentoController.java`**

```java
// backend/src/main/java/com/projeto/omnistock/service/PagamentoService.java
package com.projeto.omnistock.service;

import com.projeto.omnistock.dto.PagamentoDTO;
import com.projeto.omnistock.model.*;
import com.projeto.omnistock.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final VendaRepository vendaRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                             VendaRepository vendaRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.vendaRepository = vendaRepository;
    }

    public List<PagamentoDTO> listar() {
        return pagamentoRepository.findAll().stream().map(this::toDTO).toList();
    }

    public List<PagamentoDTO> listarPorVenda(Long vendaId) {
        return pagamentoRepository.findByVendaId(vendaId).stream().map(this::toDTO).toList();
    }

    public PagamentoDTO criar(PagamentoDTO dto) {
        var venda = vendaRepository.findById(dto.vendaId())
            .orElseThrow(() -> new RuntimeException("Venda não encontrada: " + dto.vendaId()));
        var p = new Pagamento();
        p.setVenda(venda);
        p.setTipo(TipoPagamento.valueOf(dto.tipo()));
        p.setValor(dto.valor());
        p.setParcelas(dto.parcelas() != null ? dto.parcelas() : 1);
        return toDTO(pagamentoRepository.save(p));
    }

    private PagamentoDTO toDTO(Pagamento p) {
        return new PagamentoDTO(p.getId(), p.getVenda().getId(),
            p.getTipo().name(), p.getValor(), p.getParcelas());
    }
}
```

```java
// backend/src/main/java/com/projeto/omnistock/controller/PagamentoController.java
package com.projeto.omnistock.controller;

import com.projeto.omnistock.dto.PagamentoDTO;
import com.projeto.omnistock.service.PagamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final PagamentoService service;

    public PagamentoController(PagamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PagamentoDTO> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<PagamentoDTO> criar(@RequestBody PagamentoDTO dto) {
        return ResponseEntity.status(201).body(service.criar(dto));
    }
}
```

- [ ] **Step 9: Compilar e rodar todos os testes**

```bash
cd backend && ./mvnw test
```
Expected: `BUILD SUCCESS`, sem falhas.

- [ ] **Step 10: Commit**

```bash
git add backend/src/main/java/com/projeto/omnistock/
git commit -m "feat: add remaining modules (caixa, estoque, financeiro, livro-caixa, loja, pagamentos)"
```

---

## Task 11: Teste de smoke — backend rodando completo

- [ ] **Step 1: Subir o app completo**

```bash
cd backend && ./mvnw spring-boot:run
```
Expected: `Started OmniStockApplication` no log, sem erros.

- [ ] **Step 2: Testar login via curl**

```bash
curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"admin","senha":"admin123"}'
```
Expected: JSON com `token`, `expiresIn` e `perfil: "ADMIN"`.

- [ ] **Step 3: Testar endpoint protegido com token**

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"admin","senha":"admin123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")

curl -s http://localhost:8080/api/produtos \
  -H "Authorization: Bearer $TOKEN"
```
Expected: Array JSON `[]` (vazio, mas 200 OK).

- [ ] **Step 4: Commit final do backend**

```bash
git add .
git commit -m "feat: backend OmniStock completo — todos endpoints REST + JWT"
```
