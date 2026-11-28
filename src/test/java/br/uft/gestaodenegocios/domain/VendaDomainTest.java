package br.uft.gestaodenegocios.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class VendaDomainTest {

    @Test
    @DisplayName("CT-03: Deve calcular corretamente os subtotais (RN-02) e o valor total da venda (RN-01)")
    void deveCalcularSubtotaisETotalDaVenda() {
        Produto p1 = new Produto("Teclado", new BigDecimal("15.00"), 10);
        Produto p2 = new Produto("Mouse", new BigDecimal("20.00"), 5);

        Venda venda = new Venda();
        venda.adicionarItem(p1, 2); // R$ 30,00
        venda.adicionarItem(p2, 1); // R$ 20,00

        assertEquals(new BigDecimal("30.00"), venda.getItens().get(0).getSubtotal());
        assertEquals(new BigDecimal("20.00"), venda.getItens().get(1).getSubtotal());
        assertEquals(new BigDecimal("50.00"), venda.getValorTotal());
    }
}
