package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.domain.*;
import br.uft.gestaodenegocios.service.VendaService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/vendas")
public class ApiVendaController {

    private static final Logger log = LoggerFactory.getLogger("api.vendas");
    private static final DateTimeFormatter ISO_BR = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'-03:00'");

    private final VendaService vendaService;

    public ApiVendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public ResponseEntity<Map<String, Object>> registrar(@RequestBody Map<String, Object> payload,
                                                         HttpServletRequest request) {
        // 1. Identificação (401)
        UsuarioSessao usuario = ApiAuthHelper.identificar(request);
        if (usuario == null) {
            return ApiAuthHelper.erro(HttpStatus.UNAUTHORIZED, "nao_identificado",
                "A requisição não traz identificação válida.");
        }
        // 2. Permissão (403)
        if (!PoliticaAcesso.podeRegistrarVenda(usuario)) {
            return ApiAuthHelper.erro(HttpStatus.FORBIDDEN, "sem_permissao",
                "O usuário autenticado não possui permissão para registrar vendas.");
        }

        String nomeCliente = payload.get("nomeCliente") != null ? payload.get("nomeCliente").toString() : "Consumidor Final";
        BigDecimal desconto = payload.get("percentualDesconto") != null
            ? new BigDecimal(payload.get("percentualDesconto").toString())
            : BigDecimal.ZERO;

        List<Map<String, Object>> itensPayload = (List<Map<String, Object>>) payload.get("itens");
        Map<Long, Integer> itensMap = new LinkedHashMap<>();
        if (itensPayload != null) {
            for (Map<String, Object> it : itensPayload) {
                Long prodId = Long.valueOf(it.get("produtoId").toString());
                Integer qtd = Integer.valueOf(it.get("quantidade").toString());
                itensMap.merge(prodId, qtd, Integer::sum);
            }
        }

        Venda confirmada = vendaService.confirmarVendaPorItens(
            usuario.login(), usuario.papel(), nomeCliente, itensMap, desconto
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("venda", toJson(confirmada)));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Map<String, Object>> cancelar(@PathVariable Long id,
                                                        @RequestBody(required = false) Map<String, Object> payload,
                                                        HttpServletRequest request) {
        // Ordem exata do contrato (Cap. 13): 1. Identificação -> 2. Existência -> 3. Permissão -> 4. Regras
        UsuarioSessao usuario = ApiAuthHelper.identificar(request);
        if (usuario == null) {
            return ApiAuthHelper.erro(HttpStatus.UNAUTHORIZED, "nao_identificado",
                "A requisição não traz identificação válida.");
        }

        // 2. Existência (lança 404 se não existir)
        Venda venda = vendaService.buscarPorId(id);

        // 3. Permissão (403 ANTES de checar se venda já está cancelada - 409)
        if (!PoliticaAcesso.podeCancelarVenda(usuario)) {
            log.warn("acesso_negado operacao=POST_/api/vendas/{}/cancelar login={} papel={}", id, usuario.login(), usuario.papel());
            return ApiAuthHelper.erro(HttpStatus.FORBIDDEN, "sem_permissao",
                "Apenas GESTOR ou ADMIN podem cancelar vendas confirmadas.");
        }

        // 4. Regras de estado (409 se já cancelada)
        if (venda.getStatus() == StatusVenda.CANCELADA) {
            return ApiAuthHelper.erro(HttpStatus.CONFLICT, "venda_ja_cancelada",
                "Esta venda já se encontra cancelada.");
        }

        String motivo = (payload != null && payload.get("motivo") != null)
            ? payload.get("motivo").toString()
            : "Cancelamento solicitado via API";

        Venda cancelada = vendaService.cancelarVenda(venda, motivo);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("id", cancelada.getId());
        resp.put("status", cancelada.getStatus().name());
        resp.put("motivoCancelamento", cancelada.getMotivoCancelamento());
        resp.put("valorTotal", cancelada.getValorTotal());
        return ResponseEntity.ok(Map.of("venda", resp));
    }

    private Map<String, Object> toJson(Venda v) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", v.getId());
        m.put("dataHora", v.getDataHora().atOffset(ZoneOffset.of("-03:00")).format(ISO_BR));
        m.put("operadorResponsavel", v.getOperadorResponsavel());
        m.put("nomeCliente", v.getNomeCliente());
        m.put("status", v.getStatus().name());
        m.put("subtotalBruto", v.getSubtotalBruto());
        m.put("valorDesconto", v.getValorDesconto());
        m.put("valorTotal", v.getValorTotal());
        List<Map<String, Object>> itensJson = v.getItens().stream().map(it -> {
            Map<String, Object> im = new LinkedHashMap<>();
            im.put("produtoId", it.getProduto().getId());
            im.put("nomeProduto", it.getProduto().getNome());
            im.put("quantidade", it.getQuantidade());
            im.put("precoUnitario", it.getPrecoUnitario());
            im.put("subtotal", it.getSubtotal());
            return im;
        }).toList();
        m.put("itens", itensJson);
        return m;
    }
}
