package br.uft.gestaodenegocios.domain;

public enum PapelUsuario {
    OPERADOR,
    GESTOR,
    ADMIN;

    public static PapelUsuario fromTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return PapelUsuario.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
