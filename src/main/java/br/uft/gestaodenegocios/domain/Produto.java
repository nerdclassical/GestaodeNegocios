package br.uft.gestaodenegocios.domain;

import br.uft.gestaodenegocios.exception.EstoqueInsuficienteException;
import br.uft.gestaodenegocios.exception.ProdutoInativoException;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 100)
    private String categoria = "Geral";

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "quantidade_estoque", nullable = false)
    private Integer quantidadeEstoque;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Version
    private Long versao = 0L;

    protected Produto() {
    }

    public Produto(String nome, BigDecimal preco, Integer quantidadeEstoque) {
        this(nome, "Geral", preco, quantidadeEstoque);
    }

    public Produto(String nome, String categoria, BigDecimal preco, Integer quantidadeEstoque) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço do produto deve ser maior que zero (CA-01.2).");
        }
        if (quantidadeEstoque == null || quantidadeEstoque < 0) {
            throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa (RNF-08).");
        }
        this.nome = nome.trim();
        this.categoria = (categoria == null || categoria.isBlank()) ? "Geral" : categoria.trim();
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
        this.ativo = true;
    }

    public void debitarEstoque(int quantidadeSolicitada) {
        if (!Boolean.TRUE.equals(this.ativo)) {
            throw new ProdutoInativoException("Produto inativo não pode ser incluído em venda (RN-06): " + this.nome);
        }
        if (quantidadeSolicitada <= 0) {
            throw new IllegalArgumentException("A quantidade vendida deve ser maior que zero.");
        }
        if (this.quantidadeEstoque < quantidadeSolicitada) {
            throw new EstoqueInsuficienteException(
                "Estoque insuficiente para '" + this.nome + "'. Disponível: "
                + this.quantidadeEstoque + ", solicitado: " + quantidadeSolicitada
            );
        }
        this.quantidadeEstoque -= quantidadeSolicitada;
    }

    public void creditarEstoque(int quantidadeEstornada) {
        if (quantidadeEstornada <= 0) {
            throw new IllegalArgumentException("A quantidade estornada deve ser positiva.");
        }
        this.quantidadeEstoque += quantidadeEstornada;
    }

    public void inativar() {
        this.ativo = false;
    }

    public void ativar() {
        this.ativo = true;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPreco() { return preco; }
    public Integer getQuantidadeEstoque() { return quantidadeEstoque; }
    public Boolean getAtivo() { return ativo; }
}
