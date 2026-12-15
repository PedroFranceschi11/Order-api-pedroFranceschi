-- V6: padroniza a tabela de usuários em português.
-- A V5 já foi aplicada em bancos existentes, por isso a correção é feita aqui
-- (editar a V5 quebraria o checksum do Flyway).

ALTER TABLE users RENAME TO usuarios;

ALTER SEQUENCE users_id_seq RENAME TO usuarios_id_seq;

ALTER TABLE usuarios RENAME CONSTRAINT users_pkey TO pk_usuarios;
ALTER TABLE usuarios RENAME CONSTRAINT users_login_key TO uk_usuarios_login;

ALTER TABLE usuarios ALTER COLUMN login SET NOT NULL;
ALTER TABLE usuarios ALTER COLUMN password SET NOT NULL;
ALTER TABLE usuarios ALTER COLUMN role SET NOT NULL;

ALTER TABLE usuarios
    ADD CONSTRAINT ck_usuarios_role CHECK (role IN ('ADMIN', 'USER'));
