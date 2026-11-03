
-- V3: Move o relacionamento fornecedor e prazo de entrega
-- diretamente para a tabela produto.

-- 1. Remove o produto de teste sem fornecedor.
DELETE FROM produto
WHERE id IN (
    SELECT p.id
    FROM produto p
             LEFT JOIN produto_fornecedor pf ON pf.produto_id = p.id
    WHERE pf.id IS NULL
);

-- 2. Adiciona as novas colunas.
ALTER TABLE produto
    ADD COLUMN fornecedor_id BIGINT,
ADD COLUMN prazo_entrega DATE;

-- 3. Migra os dados do relacionamento antigo.
UPDATE produto p
SET
    fornecedor_id = pf.fornecedor_id,
    prazo_entrega = pf.data_prevista_entrega
    FROM produto_fornecedor pf
WHERE pf.produto_id = p.id;

-- 4. Torna os campos obrigatórios.
ALTER TABLE produto
    ALTER COLUMN fornecedor_id SET NOT NULL,
ALTER COLUMN prazo_entrega SET NOT NULL;

-- 5. Cria a chave estrangeira.
ALTER TABLE produto
    ADD CONSTRAINT fk_produto_fornecedor
        FOREIGN KEY (fornecedor_id) REFERENCES fornecedor(id);

-- 6. Cria índice para consultas por fornecedor.
CREATE INDEX idx_produto_fornecedor_id
    ON produto(fornecedor_id);

-- 7. Remove a estrutura antiga.
DROP TABLE produto_fornecedor;
