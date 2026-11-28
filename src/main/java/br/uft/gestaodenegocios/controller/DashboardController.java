package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.service.ProdutoService;
import br.uft.gestaodenegocios.service.VendaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class DashboardController {

    private final ProdutoService produtoService;
    private final VendaService vendaService;

    public DashboardController(ProdutoService produtoService, VendaService vendaService) {
        this.produtoService = produtoService;
        this.vendaService = vendaService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        String operador = (String) session.getAttribute("operadorLogado");
        if (operador == null) {
            return "redirect:/login";
        }

        List<Produto> produtos = produtoService.listarTodos();
        long ativos = produtos.stream().filter(p -> Boolean.TRUE.equals(p.getAtivo())).count();
        long estoqueCritico = produtos.stream()
            .filter(p -> Boolean.TRUE.equals(p.getAtivo()) && p.getQuantidadeEstoque() <= 3)
            .count();

        model.addAttribute("operador", operador);
        model.addAttribute("produtos", produtos);
        model.addAttribute("totalVendido", vendaService.calcularTotalVendasConfirmadas());
        model.addAttribute("qtdVendasConfirmadas", vendaService.contarVendasConfirmadas());
        model.addAttribute("qtdProdutosAtivos", ativos);
        model.addAttribute("qtdEstoqueCritico", estoqueCritico);
        return "dashboard";
    }
}
