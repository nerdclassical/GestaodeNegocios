package br.uft.gestaodenegocios.controller;

import br.uft.gestaodenegocios.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

/**
 * Falha segura na API REST (Capítulo 13 — Seção 13.7.2):
 * Devolve códigos estáveis do contrato e nunca vaza pilha de chamadas ou nomes de tabela.
 */
@RestControllerAdvice(assignableTypes = {ApiProdutoController.class, ApiVendaController.class, SaudeController.class})
public class GlobalApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger("api.erro");

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ApiAuthHelper.erro(HttpStatus.NOT_FOUND, "recurso_inexistente", ex.getMessage());
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ResponseEntity<Map<String, Object>> tratarEstoqueInsuficiente(EstoqueInsuficienteException ex) {
        log.warn("recusa_negocio codigo=estoque_insuficiente");
        return ApiAuthHelper.erro(HttpStatus.CONFLICT, "estoque_insuficiente", ex.getMessage());
    }

    @ExceptionHandler({CarrinhoVazioException.class, ProdutoInativoException.class, NegocioException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> tratarDadosInvalidos(RuntimeException ex) {
        log.warn("recusa_validacao motivo={}", ex.getClass().getSimpleName());
        return ApiAuthHelper.erro(HttpStatus.UNPROCESSABLE_ENTITY, "dados_invalidos", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> tratarErroInesperado(Exception ex) {
        log.error("erro_interno_inesperado tipo={}", ex.getClass().getSimpleName(), ex);
        return ApiAuthHelper.erro(HttpStatus.INTERNAL_SERVER_ERROR, "erro_interno",
            "Não foi possível concluir a operação no momento.");
    }
}
