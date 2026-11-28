package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.domain.Venda;
import br.uft.gestaodenegocios.dto.ItemCarrinhoDTO;
import br.uft.gestaodenegocios.exception.NegocioException;
import br.uft.gestaodenegocios.service.ProdutoService;
import br.uft.gestaodenegocios.service.VendaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/vendas")
public class VendaController {

    private static final String CARRINHO_ATTR = "carrinhoVenda";

    private final ProdutoService produtoService;
    private final VendaService vendaService;

    public VendaController(ProdutoService produtoService, VendaService vendaService) {
        this.produtoService = produtoService;
        this.vendaService = vendaService;
    }

    @SuppressWarnings("unchecked")
    private List<ItemCarrinhoDTO> obterCarrinho(HttpSession session) {
        List<ItemCarrinhoDTO> carrinho = (List<ItemCarrinhoDTO>) session.getAttribute(CARRINHO_ATTR);
        if (carrinho == null) {
            carrinho = new ArrayList<>();
            session.setAttribute(CARRINHO_ATTR, carrinho);
        }
        return carrinho;
    }

    @GetMapping("/nova")
    public String novaVenda(HttpSession session, Model model) {
        String operador = (String) session.getAttribute("operadorLogado");
        if (operador == null) {
            return "redirect:/login";
        }

        List<ItemCarrinhoDTO> carrinho = obterCarrinho(session);
        BigDecimal total = carrinho.stream()
            .map(ItemCarrinhoDTO::getSubtotal)
            .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);

        model.addAttribute("operador", operador);
        model.addAttribute("produtosAtivos", produtoService.listarProdutosAtivos());
        model.addAttribute("carrinho", carrinho);
        model.addAttribute("totalCarrinho", total);
        return "nova-venda";
    }

    @PostMapping("/carrinho/adicionar")
    public String adicionarAoCarrinho(@RequestParam Long produtoId,
                                      @RequestParam int quantidade,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        if (quantidade <= 0) {
            redirectAttributes.addFlashAttribute("erro", "A quantidade deve ser maior que zero (UC-01 fluxo 4a).");
            return "redirect:/vendas/nova";
        }
        try {
            Produto produto = produtoService.buscarPorId(produtoId);
            List<ItemCarrinhoDTO> carrinho = obterCarrinho(session);

            boolean atualizado = false;
            for (ItemCarrinhoDTO item : carrinho) {
                if (item.getProdutoId().equals(produtoId)) {
                    item.setQuantidade(item.getQuantidade() + quantidade);
                    atualizado = true;
                    break;
                }
            }
            if (!atualizado) {
                carrinho.add(new ItemCarrinhoDTO(produto.getId(), produto.getNome(), produto.getPreco(), quantidade));
            }
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/vendas/nova";
    }

    @PostMapping("/carrinho/remover/{produtoId}")
    public String removerDoCarrinho(@PathVariable Long produtoId, HttpSession session) {
        List<ItemCarrinhoDTO> carrinho = obterCarrinho(session);
        carrinho.removeIf(item -> item.getProdutoId().equals(produtoId));
        return "redirect:/vendas/nova";
    }

    @PostMapping("/carrinho/limpar")
    public String limparCarrinho(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute(CARRINHO_ATTR);
        redirectAttributes.addFlashAttribute("sucesso", "Rascunho descartado sem alterar o estoque (UC-01 fluxo 7b).");
        return "redirect:/vendas/nova";
    }

    @PostMapping("/confirmar")
    public String confirmarVenda(@RequestParam(defaultValue = "Consumidor Final") String nomeCliente,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        String operador = (String) session.getAttribute("operadorLogado");
        if (operador == null) {
            return "redirect:/login";
        }

        List<ItemCarrinhoDTO> carrinho = obterCarrinho(session);
        Map<Long, Integer> itensMap = new LinkedHashMap<>();
        for (ItemCarrinhoDTO item : carrinho) {
            itensMap.put(item.getProdutoId(), item.getQuantidade());
        }

        try {
            Venda confirmada = vendaService.confirmarVendaPorItens(operador, nomeCliente, itensMap);
            session.removeAttribute(CARRINHO_ATTR);
            return "redirect:/vendas/" + confirmada.getId() + "/confirmada";
        } catch (NegocioException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/vendas/nova";
        }
    }

    @GetMapping("/{id}/confirmada")
    public String vendaConfirmada(@PathVariable Long id, HttpSession session, Model model) {
        String operador = (String) session.getAttribute("operadorLogado");
        if (operador == null) {
            return "redirect:/login";
        }
        model.addAttribute("operador", operador);
        model.addAttribute("venda", vendaService.buscarPorId(id));
        return "venda-confirmada";
    }

    @GetMapping("/historico")
    public String historico(HttpSession session, Model model) {
        String operador = (String) session.getAttribute("operadorLogado");
        if (operador == null) {
            return "redirect:/login";
        }
        model.addAttribute("operador", operador);
        model.addAttribute("vendas", vendaService.listarHistorico());
        return "historico-vendas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelarVenda(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            vendaService.cancelarVendaPorId(id);
            redirectAttributes.addFlashAttribute("sucesso", "Venda #" + id + " cancelada. Estoque estornado e histórico preservado (RN-05).");
        } catch (NegocioException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/vendas/historico";
    }
}
