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
