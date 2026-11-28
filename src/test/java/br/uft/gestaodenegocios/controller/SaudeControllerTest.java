package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.service.VerificadorBanco;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class SaudeControllerTest {

    static class BancoOk extends VerificadorBanco {
        BancoOk() { super(null); }
        @Override public boolean responde() { return true; }
    }

    static class BancoFora extends VerificadorBanco {
        BancoFora() { super(null); }
        @Override public boolean responde() { return false; }
    }

    @Test
    @DisplayName("CT-12a: GET /saude responde 200 com versao implantada quando banco responde (Cap. 14)")
    void deveResponder200ComVersaoQuandoBancoResponde() {
        SaudeController controller = new SaudeController(new BancoOk(), "v1.0.0");
        ResponseEntity<Map<String, Object>> resp = controller.saude();

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals("ok", resp.getBody().get("situacao"));
        assertEquals("v1.0.0", resp.getBody().get("versao"));
    }

    @Test
    @DisplayName("CT-12b: GET /saude responde 503 quando o banco está fora do ar (Cap. 14)")
    void deveResponder503QuandoBancoFalha() {
        SaudeController controller = new SaudeController(new BancoFora(), "v1.0.0");
        ResponseEntity<Map<String, Object>> resp = controller.saude();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, resp.getStatusCode());
        assertEquals("banco_indisponivel", resp.getBody().get("erro"));
    }
}
