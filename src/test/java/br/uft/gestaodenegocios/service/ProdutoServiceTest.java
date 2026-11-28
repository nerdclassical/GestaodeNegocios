package br.uft.gestaodenegocios.service;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    @DisplayName("CT-01: Deve cadastrar produto válido com preço positivo e estoque não negativo (CA-01.1)")
    void deveCadastrarProdutoValido() {
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        Produto salvo = produtoService.cadastrarProduto("Monitor 27 QHD", new BigDecimal("25.00"), 10);

        assertNotNull(salvo);
        assertEquals("Monitor 27 QHD", salvo.getNome());
        assertEquals(new BigDecimal("25.00"), salvo.getPreco());
        assertEquals(10, salvo.getQuantidadeEstoque());
        assertTrue(salvo.getAtivo());
        verify(produtoRepository, times(1)).save(any(Produto.class));
    }

    @Test
    @DisplayName("CT-02: Deve recusar cadastro de produto com preço zero ou negativo (CA-01.2)")
    void deveRecusarProdutoComPrecoInvalido() {
        assertThrows(IllegalArgumentException.class, () ->
            produtoService.cadastrarProduto("Produto Inválido", BigDecimal.ZERO, 10)
        );
        assertThrows(IllegalArgumentException.class, () ->
            produtoService.cadastrarProduto("Produto Negativo", new BigDecimal("-10.00"), 10)
        );
        verify(produtoRepository, never()).save(any());
    }
}
