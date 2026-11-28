package br.uft.gestaodenegocios.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class VerificadorBanco {

    private final JdbcTemplate jdbcTemplate;

    public VerificadorBanco(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean responde() {
        try {
            Integer resultado = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return resultado != null && resultado == 1;
        } catch (Exception e) {
            return false;
        }
    }
}
