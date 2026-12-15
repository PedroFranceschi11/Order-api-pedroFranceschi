package com.pedrofranceschi.orderapi.entities.enums;

/**
 * Valores aceitos pela constraint ck_usuarios_role (migration V6).
 * O sistema tem um único usuário, criado como ADMIN.
 */
public enum UsuarioRole {
    ADMIN,
    USER
}
