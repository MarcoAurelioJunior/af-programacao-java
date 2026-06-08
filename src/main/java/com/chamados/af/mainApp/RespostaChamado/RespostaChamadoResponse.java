package com.chamados.af.mainApp.RespostaChamado;

import java.time.LocalDateTime;

public record RespostaChamadoResponse(
        Long id,
        String mensagem,
        Long chamadoId,
        String autor,
        LocalDateTime dataResposta
) {
}