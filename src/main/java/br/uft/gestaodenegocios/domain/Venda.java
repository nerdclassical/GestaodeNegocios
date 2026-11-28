package br.uft.gestaodenegocios.domain;

import br.uft.gestaodenegocios.exception.CarrinhoVazioException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "venda")
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operador_responsavel", nullable = false, length = 120)
    private String operadorResponsavel = "operador.vendas";

    @Column(name = "nome_cliente", length = 150)
    private String nomeCliente = "Consumidor Final";

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusVenda status = StatusVenda.RASCUNHO;

    @Column(name = "subtotal_bruto", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalBruto = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "valor_desconto", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorDesconto = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "motivo_cancelamento", length = 255)
    private String motivoCancelamento;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemVenda> itens = new ArrayList<>();

    public Venda() {
    }

    public Venda(String operadorResponsavel, String nomeCliente) {
        this.operadorResponsavel = (operadorResponsavel == null || operadorResponsavel.isBlank())
            ? "operador.vendas" : operadorResponsavel.trim();
        this.nomeCliente = (nomeCliente == null || nomeCliente.isBlank())
            ? "Consumidor Final" : nomeCliente.trim();
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (this.status != StatusVenda.RASCUNHO) {
            throw new IllegalStateException("Não é possível adicionar itens a uma venda que não está em RASCUNHO.");
        }
        ItemVenda novoItem = new ItemVenda(this, produto, quantidade);
        this.itens.add(novoItem);
        recalcularTotal();
    }

    public void aplicarDesconto(BigDecimal percentual, PapelUsuario papel) {
        if (this.status != StatusVenda.RASCUNHO) {
            throw new IllegalStateException("Só é possível aplicar desconto em uma venda em RASCUNHO.");
        }
        recalcularSubtotalBruto();
        this.valorDesconto = PoliticaDesconto.calcularDesconto(this.subtotalBruto, percentual, papel);
        this.valorTotal = this.subtotalBruto.subtract(this.valorDesconto).setScale(2, RoundingMode.HALF_UP);
    }

    private void recalcularSubtotalBruto() {
        this.subtotalBruto = this.itens.stream()
            .map(ItemVenda::getSubtotal)
            .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
    }

    public void recalcularTotal() {
        // RN-01 atualizado (Cap. 15): total = soma dos subtotais menos desconto autorizado
        recalcularSubtotalBruto();
        this.valorTotal = this.subtotalBruto.subtract(this.valorDesconto).setScale(2, RoundingMode.HALF_UP);
    }

    public void confirmar() {
        if (this.status != StatusVenda.RASCUNHO) {
            throw new IllegalStateException("Apenas vendas em RASCUNHO podem ser confirmadas.");
        }
        if (this.itens.isEmpty()) {
            throw new CarrinhoVazioException("Não é possível confirmar uma venda com o carrinho vazio (CA-02.3).");
        }
        recalcularTotal();
        this.status = StatusVenda.CONFIRMADA;
        this.dataHora = LocalDateTime.now();
    }

    public void cancelar() {
        cancelar("Cancelamento operacional");
    }

    public void cancelar(String motivo) {
        // RN-05: venda confirmada não é apagada fisicamente; cancelamento preserva histórico
        if (this.status == StatusVenda.CANCELADA) {
            throw new IllegalStateException("A venda já está cancelada.");
        }
        this.status = StatusVenda.CANCELADA;
        this.motivoCancelamento = (motivo == null || motivo.isBlank()) ? "Cancelamento operacional" : motivo.trim();
    }

    public Long getId() { return id; }
    public String getOperadorResponsavel() { return operadorResponsavel; }
    public String getNomeCliente() { return nomeCliente; }
    public LocalDateTime getDataHora() { return dataHora; }
    public StatusVenda getStatus() { return status; }
    public BigDecimal getSubtotalBruto() { return subtotalBruto; }
    public BigDecimal getValorDesconto() { return valorDesconto; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public String getMotivoCancelamento() { return motivoCancelamento; }
    public List<ItemVenda> getItens() { return Collections.unmodifiableList(itens); }
}
