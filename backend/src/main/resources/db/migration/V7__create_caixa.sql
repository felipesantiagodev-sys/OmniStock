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
