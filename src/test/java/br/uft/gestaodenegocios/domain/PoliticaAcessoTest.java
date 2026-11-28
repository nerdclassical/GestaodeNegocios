package br.uft.gestaodenegocios.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PoliticaAcessoTest {

    @ParameterizedTest
    @DisplayName("CT-10a: Apenas GESTOR e ADMIN podem gerenciar produtos (Cap. 13)")
    @CsvSource({
        "operador.vendas, OPERADOR, false",
        "gestor.loja, GESTOR, true",
        "admin.sistema, ADMIN, true"
    })
    void deveValidarPermissaoGerenciarProduto(String login, PapelUsuario papel, boolean esperado) {
        UsuarioSessao usuario = new UsuarioSessao(login, papel);
        assertEquals(esperado, PoliticaAcesso.podeGerenciarProduto(usuario));
    }

    @ParameterizedTest
    @DisplayName("CT-10b: Apenas GESTOR e ADMIN podem cancelar vendas confirmadas (Cap. 13)")
    @CsvSource({
        "operador.vendas, OPERADOR, false",
        "gestor.loja, GESTOR, true",
        "admin.sistema, ADMIN, true"
    })
    void deveValidarPermissaoCancelarVenda(String login, PapelUsuario papel, boolean esperado) {
        UsuarioSessao usuario = new UsuarioSessao(login, papel);
        assertEquals(esperado, PoliticaAcesso.podeCancelarVenda(usuario));
    }
}
