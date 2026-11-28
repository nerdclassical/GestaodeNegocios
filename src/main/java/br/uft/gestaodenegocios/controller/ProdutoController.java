package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.service.ProdutoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        String operador = (String) session.getAttribute("operadorLogado");
        if (operador == null) {
            return "redirect:/login";
        }
        model.addAttribute("operador", operador);
        model.addAttribute("produtos", produtoService.listarTodos());
        return "produtos";
    }

    @PostMapping
    public String cadastrar(@RequestParam String nome,
                            @RequestParam(defaultValue = "Geral") String categoria,
                            @RequestParam BigDecimal preco,
                            @RequestParam Integer quantidadeEstoque,
                            RedirectAttributes redirectAttributes) {
        try {
            produtoService.cadastrarProduto(nome, categoria, preco, quantidadeEstoque);
            redirectAttributes.addFlashAttribute("sucesso", "Produto '" + nome + "' cadastrado com sucesso (CA-01.1).");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/alternar-status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        produtoService.alternarStatus(id);
        redirectAttributes.addFlashAttribute("sucesso", "Status do produto #" + id + " atualizado (RN-06).");
        return "redirect:/produtos";
    }
}
