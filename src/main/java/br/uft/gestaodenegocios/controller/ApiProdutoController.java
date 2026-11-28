package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.domain.PoliticaAcesso;
import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.domain.UsuarioSessao;
import br.uft.gestaodenegocios.service.ProdutoService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produtos")
public class ApiProdutoController {

    private static final Logger log = LoggerFactory.getLogger("api.produtos");
    private final ProdutoService produtoService;

    public ApiProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listar(@RequestParam(required = false) String busca,
                                                      HttpServletRequest request) {
        UsuarioSessao usuario = ApiAuthHelper.identificar(request);
        if (usuario == null) {
            log.warn("acesso_recusado operacao=GET_/api/produtos motivo=nao_identificado");
            return ApiAuthHelper.erro(HttpStatus.UNAUTHORIZED, "nao_identificado",
                "A requisição não traz identificação válida.");
        }
        List<Map<String, Object>> lista = produtoService.buscarAtivosPorNome(busca).stream()
            .map(this::toJson)
            .toList();
        return ResponseEntity.ok(Map.of("produtos", lista));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> criar(@RequestBody Map<String, Object> payload,
                                                     HttpServletRequest request) {
        UsuarioSessao usuario = ApiAuthHelper.identificar(request);
        if (usuario == null) {
            return ApiAuthHelper.erro(HttpStatus.UNAUTHORIZED, "nao_identificado",
                "A requisição não traz identificação válida.");
        }
        if (!PoliticaAcesso.podeGerenciarProduto(usuario)) {
            log.warn("acesso_negado operacao=POST_/api/produtos login={} papel={}", usuario.login(), usuario.papel());
            return ApiAuthHelper.erro(HttpStatus.FORBIDDEN, "sem_permissao",
                "O usuário autenticado não possui permissão para cadastrar produtos.");
        }

        String nome = payload.get("nome") != null ? payload.get("nome").toString() : null;
        String categoria = payload.get("categoria") != null ? payload.get("categoria").toString() : "Geral";
        BigDecimal preco = payload.get("preco") != null ? new BigDecimal(payload.get("preco").toString()) : null;
        Integer estoque = payload.get("quantidadeEstoque") != null ? Integer.valueOf(payload.get("quantidadeEstoque").toString()) : null;

        Produto salvo = produtoService.cadastrarProduto(nome, categoria, preco, estoque);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("produto", toJson(salvo)));
    }

    private Map<String, Object> toJson(Produto p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("nome", p.getNome());
        m.put("categoria", p.getCategoria());
        m.put("preco", p.getPreco());
        m.put("quantidadeEstoque", p.getQuantidadeEstoque());
        m.put("ativo", p.getAtivo());
        return m;
    }
}
