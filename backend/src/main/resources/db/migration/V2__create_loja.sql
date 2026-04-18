CREATE TABLE loja (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(200) NOT NULL,
    cnpj VARCHAR(20),
    endereco VARCHAR(300),
    telefone VARCHAR(20)
);
INSERT INTO loja (nome) VALUES ('Minha Loja');
