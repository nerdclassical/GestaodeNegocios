package br.uft.gestaodenegocios.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class ItemCarrinhoDTO implements Serializable {
    private Long produtoId;
    private String nomeProduto;
    private BigDecimal precoUnitario;
    private int quantidade;

    public ItemCarrinhoDTO(Long produtoId, String nomeProduto, BigDecimal precoUnitario, int quantidade) {
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getProdutoId() { return produtoId; }
    public String getNomeProduto() { return nomeProduto; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
}
