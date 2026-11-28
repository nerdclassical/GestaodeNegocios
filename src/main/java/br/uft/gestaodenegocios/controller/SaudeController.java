package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.service.VerificadorBanco;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Verificação de saúde sem autenticação e sem dados pessoais (Capítulo 14 — Seção 14.9.1).
 */
@RestController
public class SaudeController {

    private static final Logger log = LoggerFactory.getLogger("saude");

    private final VerificadorBanco verificadorBanco;
    private final String versao;

    public SaudeController(VerificadorBanco verificadorBanco,
                           @Value("${app.versao:v1.0.0}") String versao) {
        this.verificadorBanco = verificadorBanco;
        this.versao = versao;
    }

    @GetMapping("/saude")
    public ResponseEntity<Map<String, Object>> saude() {
        if (!verificadorBanco.responde()) {
            log.error("verificacao_saude_falhou motivo=banco_indisponivel versao={}", versao);
            Map<String, Object> erro = new LinkedHashMap<>();
            erro.put("erro", "banco_indisponivel");
            erro.put("mensagem", "O serviço não conseguiu acessar o banco de dados no momento.");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(erro);
        }
        Map<String, Object> ok = new LinkedHashMap<>();
        ok.put("situacao", "ok");
        ok.put("versao", versao);
        return ResponseEntity.ok(ok);
    }
}
