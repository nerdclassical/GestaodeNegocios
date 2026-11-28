package br.uft.gestaodenegocios.domain;

import br.uft.gestaodenegocios.exception.NegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class PoliticaDescontoTest {

    @ParameterizedTest
    @DisplayName("CT-13a: Valores limite aceitos de desconto por perfil (Cap. 15)")
    @CsvSource({
        "100.00, 0.00, OPERADOR, 0.00",
        "100.00, 10.00, OPERADOR, 10.00",
        "200.00, 15.00, GESTOR, 30.00",
        "200.00, 20.00, ADMIN, 40.00"
    })
    void deveCalcularDescontoDentroDoLimite(String bruto, String pct, PapelUsuario papel, String esperado) {
        BigDecimal resultado = PoliticaDesconto.calcularDesconto(new BigDecimal(bruto), new BigDecimal(pct), papel);
        assertEquals(new BigDecimal(esperado), resultado);
    }

    @ParameterizedTest
    @DisplayName("CT-13b: Valores limite recusados de desconto acima da alçada ou negativos (Cap. 15)")
    @CsvSource({
        "100.00, -0.01, OPERADOR",
        "100.00, 10.01, OPERADOR",
        "100.00, 20.01, GESTOR"
    })
    void deveRecusarDescontoAcimaDoLimite(String bruto, String pct, PapelUsuario papel) {
        assertThrows(NegocioException.class, () ->
            PoliticaDesconto.calcularDesconto(new BigDecimal(bruto), new BigDecimal(pct), papel)
        );
    }
}
