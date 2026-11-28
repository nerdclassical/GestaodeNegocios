package br.uft.gestaodenegocios.service;

import br.uft.gestaodenegocios.domain.PapelUsuario;
import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.domain.StatusVenda;
import br.uft.gestaodenegocios.domain.Venda;
import br.uft.gestaodenegocios.exception.CarrinhoVazioException;
import br.uft.gestaodenegocios.exception.RecursoNaoEncontradoException;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import br.uft.gestaodenegocios.repository.VendaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class VendaService {

    private static final Logger log = LoggerFactory.getLogger("vendas");

    private final VendaRepository vendaRepository;
    private final EstoqueService estoqueService;
    private ProdutoRepository produtoRepository;

    public VendaService(VendaRepository vendaRepository, EstoqueService estoqueService) {
        this.vendaRepository = vendaRepository;
        this.estoqueService = estoqueService;
    }

    @Autowired
    public VendaService(VendaRepository vendaRepository, EstoqueService estoqueService, ProdutoRepository produtoRepository) {
        this.vendaRepository = vendaRepository;
        this.estoqueService = estoqueService;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda confirmarVenda(Venda venda) {
        // RN-04 e RNF-03: confirmação da venda e atualização de estoque na mesma transação
        venda.confirmar();
        estoqueService.validarEBaixarEstoque(venda.getItens());
        Venda salva = vendaRepository.save(venda);
        log.info("venda_confirmada vendaId={} operador={} total={} desconto={}",
            salva.getId(), salva.getOperadorResponsavel(), salva.getValorTotal(), salva.getValorDesconto());
        return salva;
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda confirmarVendaPorItens(String operador, String nomeCliente, Map<Long, Integer> itensPorProdutoId) {
        return confirmarVendaPorItens(operador, PapelUsuario.OPERADOR, nomeCliente, itensPorProdutoId, BigDecimal.ZERO);
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda confirmarVendaPorItens(String operador,
                                        PapelUsuario papel,
                                        String nomeCliente,
                                        Map<Long, Integer> itensPorProdutoId,
                                        BigDecimal percentualDesconto) {
        if (itensPorProdutoId == null || itensPorProdutoId.isEmpty()) {
            log.warn("venda_recusada motivo=carrinho_vazio operador={}", operador);
            throw new CarrinhoVazioException("Adicione pelo menos um item ao carrinho antes de confirmar (CA-02.3).");
        }
        Venda venda = new Venda(operador, nomeCliente);
        for (Map.Entry<Long, Integer> entry : itensPorProdutoId.entrySet()) {
            Produto produto = produtoRepository.findById(entry.getKey())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: #" + entry.getKey()));
            venda.adicionarItem(produto, entry.getValue());
        }
        if (percentualDesconto != null && percentualDesconto.compareTo(BigDecimal.ZERO) != 0) {
            venda.aplicarDesconto(percentualDesconto, papel);
        }
        return confirmarVenda(venda);
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda cancelarVenda(Venda venda) {
        return cancelarVenda(venda, "Cancelamento operacional");
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda cancelarVenda(Venda venda, String motivo) {
        boolean estavaConfirmada = venda.getStatus() == StatusVenda.CONFIRMADA;
        venda.cancelar(motivo);
        if (estavaConfirmada) {
            estoqueService.estornarEstoque(venda.getItens());
        }
        Venda salva = vendaRepository.save(venda);
        log.info("venda_cancelada vendaId={} status={} estornoAplicado={}",
            salva.getId(), salva.getStatus(), estavaConfirmada);
        return salva;
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda cancelarVendaPorId(Long vendaId) {
        return cancelarVendaPorId(vendaId, "Cancelamento operacional");
    }

    @Transactional(rollbackFor = Exception.class)
    public Venda cancelarVendaPorId(Long vendaId, String motivo) {
        Venda venda = buscarPorId(vendaId);
        return cancelarVenda(venda, motivo);
    }

    @Transactional(readOnly = true)
    public List<Venda> listarHistorico() {
        return vendaRepository.findAllByOrderByDataHoraDesc();
    }

    @Transactional(readOnly = true)
    public Venda buscarPorId(Long id) {
        return vendaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada: #" + id));
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularTotalVendasConfirmadas() {
        return vendaRepository.findByStatus(StatusVenda.CONFIRMADA).stream()
            .map(Venda::getValorTotal)
            .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public long contarVendasConfirmadas() {
        return vendaRepository.findByStatus(StatusVenda.CONFIRMADA).size();
    }
}
