package br.uft.gestaodenegocios.domain;

/**
 * Política de acesso centralizada no domínio (Capítulo 13 — Tabela 13.4).
 * Separa autenticação ("quem é você") de autorização ("o que você pode fazer").
 */
public final class PoliticaAcesso {

    private PoliticaAcesso() {
    }

    public static boolean podeConsultarEstoque(UsuarioSessao usuario) {
        return usuario != null && usuario.valido();
    }

    public static boolean podeGerenciarProduto(UsuarioSessao usuario) {
        if (usuario == null || !usuario.valido()) {
            return false;
        }
        return usuario.papel() == PapelUsuario.GESTOR || usuario.papel() == PapelUsuario.ADMIN;
    }

    public static boolean podeRegistrarVenda(UsuarioSessao usuario) {
        return usuario != null && usuario.valido();
    }

    public static boolean podeCancelarVenda(UsuarioSessao usuario) {
        if (usuario == null || !usuario.valido()) {
            return false;
        }
        return usuario.papel() == PapelUsuario.GESTOR || usuario.papel() == PapelUsuario.ADMIN;
    }
}
