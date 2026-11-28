package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.domain.PapelUsuario;
import br.uft.gestaodenegocios.domain.UsuarioSessao;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.LinkedHashMap;
import java.util.Map;

final class ApiAuthHelper {

    private ApiAuthHelper() {
    }

    static UsuarioSessao identificar(HttpServletRequest request) {
        String login = request.getHeader("X-Usuario-Login");
        String papelTxt = request.getHeader("X-Usuario-Papel");
        PapelUsuario papel = PapelUsuario.fromTexto(papelTxt);
        if (login == null || login.isBlank() || papel == null) {
            return null;
        }
        return new UsuarioSessao(login.trim(), papel);
    }

    static ResponseEntity<Map<String, Object>> erro(HttpStatus status, String codigo, String mensagem) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("erro", codigo);
        body.put("mensagem", mensagem);
        return ResponseEntity.status(status).body(body);
    }
}
