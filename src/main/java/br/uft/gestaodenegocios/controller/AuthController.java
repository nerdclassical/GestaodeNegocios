package br.uft.gestaodenegocios.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @GetMapping("/")
    public String home(HttpSession session) {
        if (session.getAttribute("operadorLogado") != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String telaLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String autenticar(@RequestParam String login, HttpSession session) {
        String usuario = (login == null || login.isBlank()) ? "operador.vendas" : login.trim();
        session.setAttribute("operadorLogado", usuario);
        return "redirect:/dashboard";
    }

    @GetMapping("/logout")
    public String sair(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
