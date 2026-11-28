package br.uft.gestaodenegocios.service;

import br.uft.gestaodenegocios.domain.ItemVenda;
import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EstoqueService {

    private final ProdutoRepository produtoRepository;

    public EstoqueService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public void validarEBaixarEstoque(List<ItemVenda> itens) {
        for (ItemVenda item : itens) {
            Produto produto = item.getProduto();
            produto.debitarEstoque(item.getQuantidade());
            produtoRepository.save(produto);
        }
    }

    @Transactional
    public void estornarEstoque(List<ItemVenda> itens) {
        for (ItemVenda item : itens) {
            Produto produto = item.getProduto();
            produto.creditarEstoque(item.getQuantidade());
            produtoRepository.save(produto);
        }
    }
}
