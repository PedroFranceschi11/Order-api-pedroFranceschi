
CREATE TABLE categoria (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    CONSTRAINT uk_categoria_nome UNIQUE (nome)
);


INSERT INTO categoria (nome)
SELECT DISTINCT categoria
FROM produto
WHERE categoria IS NOT NULL;


CREATE TABLE produto_categoria (
    produto_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,

    CONSTRAINT pk_produto_categoria
    PRIMARY KEY (produto_id, categoria_id),

    CONSTRAINT fk_produto_categoria_produto
    FOREIGN KEY (produto_id) REFERENCES produto(id)
    ON DELETE CASCADE,

    CONSTRAINT fk_produto_categoria_categoria
    FOREIGN KEY (categoria_id) REFERENCES categoria(id)
    ON DELETE CASCADE
);

INSERT INTO produto_categoria (produto_id, categoria_id)
SELECT p.id, c.id
FROM produto p
JOIN categoria c ON c.nome = p.categoria;

ALTER TABLE produto
DROP CONSTRAINT ck_produto_categoria;

ALTER TABLE produto
DROP COLUMN categoria;

CREATE INDEX idx_produto_categoria_categoria_id
    ON produto_categoria(categoria_id);
