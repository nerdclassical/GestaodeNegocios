package br.uft.gestaodenegocios.integration;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.domain.StatusVenda;
import br.uft.gestaodenegocios.domain.Venda;
import br.uft.gestaodenegocios.exception.EstoqueInsuficienteException;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import br.uft.gestaodenegocios.repository.VendaRepository;
import br.uft.gestaodenegocios.service.VendaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VendaIntegrationTest {

    @Autowired
    private VendaService vendaService;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Test
    @DisplayName("CT-09: Deve executar rollback completo quando o 2º item do carrinho não tem estoque (RNF-03 / RN-04)")
    void deveFazerRollbackCompletoQuandoSegundoItemFalhar() {
        Produto p1 = produtoRepository.save(new Produto("Item Rollback A", "Testes", new BigDecimal("50.00"), 10));
        Produto p2 = produtoRepository.save(new Produto("Item Rollback B", "Testes", new BigDecimal("100.00"), 1));
        long vendasAntes = vendaRepository.count();

        Map<Long, Integer> carrinho = new LinkedHashMap<>();
        carrinho.put(p1.getId(), 3); // Teria estoque (10 >= 3)
        carrinho.put(p2.getId(), 5); // Falha aqui (1 < 5)

        assertThrows(EstoqueInsuficienteException.class, () ->
            vendaService.confirmarVendaPorItens("operador.teste", "Cliente Rollback", carrinho)
        );

        Produto p1Atualizado = produtoRepository.findById(p1.getId()).orElseThrow();
        Produto p2Atualizado = produtoRepository.findById(p2.getId()).orElseThrow();

        assertEquals(10, p1Atualizado.getQuantidadeEstoque(), "Estoque do 1º item não pode ter sido descontado após rollback");
        assertEquals(1, p2Atualizado.getQuantidadeEstoque(), "Estoque do 2º item deve permanecer intacto");
        assertEquals(vendasAntes, vendaRepository.count(), "Nenhuma venda deve ser persistida em caso de erro");
    }

    @Test
    @DisplayName("Integração ponta a ponta: Confirmar venda e posteriormente cancelar com estorno real no banco")
    void deveConfirmarECancelarVendaComEstornoNoBanco() {
        Produto p = produtoRepository.save(new Produto("SSD 1TB NVMe", "Armazenamento", new BigDecimal("400.00"), 5));

        Map<Long, Integer> carrinho = Map.of(p.getId(), 2);
        Venda confirmada = vendaService.confirmarVendaPorItens("operador.teste", "Cliente Real", carrinho);

        assertEquals(StatusVenda.CONFIRMADA, confirmada.getStatus());
        assertEquals(new BigDecimal("800.00"), confirmada.getValorTotal());
        assertEquals(3, produtoRepository.findById(p.getId()).orElseThrow().getQuantidadeEstoque());

        Venda cancelada = vendaService.cancelarVendaPorId(confirmada.getId());
        assertEquals(StatusVenda.CANCELADA, cancelada.getStatus());
        assertEquals(5, produtoRepository.findById(p.getId()).orElseThrow().getQuantidadeEstoque());
    }
}
