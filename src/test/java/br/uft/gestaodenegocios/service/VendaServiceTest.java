package br.uft.gestaodenegocios.service;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.domain.StatusVenda;
import br.uft.gestaodenegocios.domain.Venda;
import br.uft.gestaodenegocios.exception.CarrinhoVazioException;
import br.uft.gestaodenegocios.exception.EstoqueInsuficienteException;
import br.uft.gestaodenegocios.exception.ProdutoInativoException;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import br.uft.gestaodenegocios.repository.VendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    private EstoqueService estoqueService;
    private VendaService vendaService;

    @BeforeEach
    void setUp() {
        estoqueService = new EstoqueService(produtoRepository);
        vendaService = new VendaService(vendaRepository, estoqueService);
    }

    @Test
    @DisplayName("CT-04: Deve confirmar venda e decrementar estoque na mesma operação (CA-02.1 / RN-04)")
    void deveConfirmarVendaEDecrementarEstoque() {
        Produto produto = new Produto("Teclado Mecânico", new BigDecimal("250.00"), 10);
        Venda venda = new Venda();
        venda.adicionarItem(produto, 3);

        when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));

        Venda confirmada = vendaService.confirmarVenda(venda);

        assertEquals(StatusVenda.CONFIRMADA, confirmada.getStatus());
        assertEquals(7, produto.getQuantidadeEstoque());
        verify(vendaRepository, times(1)).save(venda);
    }

    @Test
    @DisplayName("CT-05: Deve recusar venda quando estoque for insuficiente e manter saldo intacto (CA-02.2 / RN-03)")
    void deveRecusarVendaPorEstoqueInsuficiente() {
        Produto produto = new Produto("Monitor 27", new BigDecimal("1350.00"), 2);
        Venda venda = new Venda();
        venda.adicionarItem(produto, 5);

        assertThrows(EstoqueInsuficienteException.class, () -> vendaService.confirmarVenda(venda));
        assertEquals(2, produto.getQuantidadeEstoque());
        verify(vendaRepository, never()).save(any());
    }

    @Test
    @DisplayName("CT-06: Deve impedir confirmação de venda com carrinho vazio (CA-02.3)")
    void deveRecusarVendaComCarrinhoVazio() {
        Venda vendaVazia = new Venda();
        assertThrows(CarrinhoVazioException.class, () -> vendaService.confirmarVenda(vendaVazia));
        verify(vendaRepository, never()).save(any());
    }

    @Test
    @DisplayName("CT-07: Deve impedir inclusão de produto inativo em uma nova venda (RN-06)")
    void deveRecusarProdutoInativo() {
        Produto produto = new Produto("Cabo HDMI", new BigDecimal("45.00"), 5);
        produto.inativar();

        Venda venda = new Venda();
        assertThrows(ProdutoInativoException.class, () -> venda.adicionarItem(produto, 1));
    }

    @Test
    @DisplayName("CT-08: Deve cancelar venda confirmada estornando estoque e preservando histórico (RN-05 / HU-11)")
    void deveCancelarVendaPreservandoHistoricoEEstornandoEstoque() {
        Produto produto = new Produto("Mouse Sem Fio", new BigDecimal("180.00"), 8);
        Venda venda = new Venda();
        venda.adicionarItem(produto, 2);

        when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));

        vendaService.confirmarVenda(venda);
        assertEquals(6, produto.getQuantidadeEstoque());

        Venda cancelada = vendaService.cancelarVenda(venda);
        assertEquals(StatusVenda.CANCELADA, cancelada.getStatus());
        assertEquals(8, produto.getQuantidadeEstoque());
    }
}
