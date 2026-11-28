package br.uft.gestaodenegocios.domain;

import br.uft.gestaodenegocios.exception.NegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Evolução planejada do Capítulo 15 isolada pelo Critério de Parnas (D-01).
 * Alçada de desconto: OPERADOR até 10%, GESTOR/ADMIN até 20%.
 */
public final class PoliticaDesconto {

    public static final BigDecimal LIMITE_OPERADOR = new BigDecimal("10.00");
    public static final BigDecimal LIMITE_GESTOR = new BigDecimal("20.00");
    private static final BigDecimal CEM = new BigDecimal("100");

    private PoliticaDesconto() {
    }

    public static BigDecimal limitePermitidoPara(PapelUsuario papel) {
        if (papel == PapelUsuario.GESTOR || papel == PapelUsuario.ADMIN) {
            return LIMITE_GESTOR;
        }
        return LIMITE_OPERADOR;
    }

    public static BigDecimal calcularDesconto(BigDecimal subtotalBruto, BigDecimal percentual, PapelUsuario papel) {
        if (percentual == null || percentual.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (percentual.compareTo(BigDecimal.ZERO) < 0) {
            throw new NegocioException("O percentual de desconto não pode ser negativo.");
        }
        BigDecimal limite = limitePermitidoPara(papel);
        if (percentual.compareTo(limite) > 0) {
            throw new NegocioException(
                "Desconto de " + percentual + "% excede o limite de " + limite + "% permitido para o perfil " + papel + "."
            );
        }
        return subtotalBruto.multiply(percentual)
            .divide(CEM, 2, RoundingMode.HALF_UP);
    }
}
