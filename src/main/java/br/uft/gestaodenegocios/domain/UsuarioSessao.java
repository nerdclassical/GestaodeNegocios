package br.uft.gestaodenegocios.domain;

public record UsuarioSessao(String login, PapelUsuario papel) {
    public boolean valido() {
        return login != null && !login.isBlank() && papel != null;
    }
}
