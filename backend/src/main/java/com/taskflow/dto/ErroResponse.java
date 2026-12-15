package com.taskflow.dto;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ErroResponse(
        int status,
        String mensagem,
        List<ErroCampo> erros,
        LocalDateTime timestamp) {

    public record ErroCampo(String campo, String mensagem) {
    }

    public static ErroResponse de(HttpStatus status, String mensagem) {
        return de(status, mensagem, List.of());
    }

    public static ErroResponse de(HttpStatus status, String mensagem, List<ErroCampo> erros) {
        return new ErroResponse(status.value(), mensagem, erros, LocalDateTime.now());
    }
}
