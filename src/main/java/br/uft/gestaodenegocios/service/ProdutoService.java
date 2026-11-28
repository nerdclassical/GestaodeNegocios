package br.uft.gestaodenegocios.service;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.exception.RecursoNaoEncontradoException;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    private static final Logger log = LoggerFactory.getLogger("produtos");

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public Produto cadastrarProduto(String nome, BigDecimal preco, Integer quantidadeInicial) {
        return cadastrarProduto(nome, "Geral", preco, quantidadeInicial);
    }

    @Transactional
    public Produto cadastrarProduto(String nome, String categoria, BigDecimal preco, Integer quantidadeInicial) {
        Produto novoProduto = new Produto(nome, categoria, preco, quantidadeInicial);
        Produto salvo = produtoRepository.save(novoProduto);
        log.info("produto_cadastrado produtoId={} categoria={} estoqueInicial={}",
            salvo.getId(), salvo.getCategoria(), salvo.getQuantidadeEstoque());
        return salvo;
    }

    @Transactional(readOnly = true)
    public List<Produto> listarProdutosAtivos() {
        return produtoRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarAtivosPorNome(String termo) {
        if (termo == null || termo.isBlank()) {
            return listarProdutosAtivos();
        }
        // Consulta parametrizada via Spring Data JPA (Capítulo 13 — prevenção de SQL Injection)
        return produtoRepository.findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNomeAsc(termo.trim());
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return produtoRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: #" + id));
    }

    @Transactional
    public void alternarStatus(Long id) {
        Produto produto = buscarPorId(id);
        if (Boolean.TRUE.equals(produto.getAtivo())) {
            produto.inativar();
        } else {
            produto.ativar();
        }
        produtoRepository.save(produto);
        log.info("produto_status_alterado produtoId={} ativo={}", produto.getId(), produto.getAtivo());
    }
}
