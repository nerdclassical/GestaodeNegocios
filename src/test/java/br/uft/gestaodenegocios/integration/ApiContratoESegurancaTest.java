package br.uft.gestaodenegocios.integration;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.domain.Venda;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import br.uft.gestaodenegocios.service.VendaService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiContratoESegurancaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private VendaService vendaService;

    private Set<String> chavesDe(JsonNode node) {
        Set<String> keys = new TreeSet<>();
        Iterator<String> it = node.fieldNames();
        while (it.hasNext()) keys.add(it.next());
        return keys;
    }

    @Test
    @DisplayName("CT-10c: Requisição sem identificação responde 401 nao_identificado (Cap. 13)")
    void deveResponder401SemIdentificacao() throws Exception {
        mockMvc.perform(get("/api/produtos"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.erro").value("nao_identificado"));
    }

    @Test
    @DisplayName("CT-10d: OPERADOR tentando cadastrar produto recebe 403 sem_permissao (Cap. 13)")
    void operadorNaoPodeCadastrarProduto() throws Exception {
        String body = "{\"nome\":\"Item Restrito\",\"preco\":50.00,\"quantidadeEstoque\":5}";
        mockMvc.perform(post("/api/produtos")
                .header("X-Usuario-Login", "operador.teste")
                .header("X-Usuario-Papel", "OPERADOR")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.erro").value("sem_permissao"));
    }

    @Test
    @DisplayName("CT-10e: Ordem de conferência — OPERADOR tentando cancelar venda já cancelada recebe 403 e não 409 (Cap. 13)")
    void deveChecarPermissaoAntesDeRegraDeEstadoNoCancelamento() throws Exception {
        Produto p = produtoRepository.save(new Produto("Cabo Teste Ordem", "Testes", new BigDecimal("30.00"), 10));
        Venda v = vendaService.confirmarVendaPorItens("operador.teste", "Cliente Ordem", Map.of(p.getId(), 1));
        vendaService.cancelarVendaPorId(v.getId());

        mockMvc.perform(post("/api/vendas/" + v.getId() + "/cancelar")
                .header("X-Usuario-Login", "operador.teste")
                .header("X-Usuario-Papel", "OPERADOR"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.erro").value("sem_permissao"));
    }

    @Test
    @DisplayName("CT-11: Entrada maliciosa com aspas (SQL Injection) na busca não quebra nem vaza dados (Cap. 13)")
    void buscaParametrizadaResisteAEntradaComAspas() throws Exception {
        mockMvc.perform(get("/api/produtos")
                .param("busca", "' OR '1'='1")
                .header("X-Usuario-Login", "operador.teste")
                .header("X-Usuario-Papel", "OPERADOR"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.produtos").isArray())
            .andExpect(jsonPath("$.produtos.length()").value(0));
    }

    @Test
    @DisplayName("Contrato Cap. 12: POST /api/vendas devolve 201 com chaves idênticas a contrato/exemplos/venda-criada.json")
    void vendaCriadaSegueContratoJson() throws Exception {
        Produto p = produtoRepository.save(new Produto("Mouse Contrato", "Periféricos", new BigDecimal("100.00"), 10));
        String body = "{\"nomeCliente\":\"Cliente Contrato\",\"percentualDesconto\":10,\"itens\":[{\"produtoId\":" + p.getId() + ",\"quantidade\":2}]}";

        MvcResult res = mockMvc.perform(post("/api/vendas")
                .header("X-Usuario-Login", "operador.teste")
                .header("X-Usuario-Papel", "OPERADOR")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.venda.subtotalBruto").value(200.00))
            .andExpect(jsonPath("$.venda.valorDesconto").value(20.00))
            .andExpect(jsonPath("$.venda.valorTotal").value(180.00))
            .andReturn();

        JsonNode esperado = objectMapper.readTree(Files.readString(Path.of("contrato/exemplos/venda-criada.json")));
        JsonNode obtido = objectMapper.readTree(res.getResponse().getContentAsString());
        assertEquals(chavesDe(esperado.get("venda")), chavesDe(obtido.get("venda")));
    }

    @Test
    @DisplayName("Contrato Cap. 12: Estoque insuficiente devolve 409 com chaves idênticas ao exemplo")
    void estoqueInsuficienteSegueContrato409() throws Exception {
        Produto p = produtoRepository.save(new Produto("Monitor Contrato", "Monitores", new BigDecimal("900.00"), 1));
        String body = "{\"nomeCliente\":\"Cliente 409\",\"itens\":[{\"produtoId\":" + p.getId() + ",\"quantidade\":5}]}";

        MvcResult res = mockMvc.perform(post("/api/vendas")
                .header("X-Usuario-Login", "operador.teste")
                .header("X-Usuario-Papel", "OPERADOR")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.erro").value("estoque_insuficiente"))
            .andReturn();

        JsonNode esperado = objectMapper.readTree(Files.readString(Path.of("contrato/exemplos/erro-estoque-insuficiente.json")));
        JsonNode obtido = objectMapper.readTree(res.getResponse().getContentAsString());
        assertEquals(chavesDe(esperado), chavesDe(obtido));
    }

    @Test
    @DisplayName("Contrato Cap. 14: GET /saude devolve 200 sem exigir autenticação")
    void saudeResponde200SemAutenticacao() throws Exception {
        mockMvc.perform(get("/saude"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.situacao").value("ok"))
            .andExpect(jsonPath("$.versao").value("v1.0.0"));
    }
}
