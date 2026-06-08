
package com.chamados.af.mainApp.Chamado;


import com.chamados.af.user.Prioridade;
import com.chamados.af.user.StatusChamado;
import java.time.LocalDateTime;

public record ChamadoResponse(
        Long id,
        String titulo,
        String descricao,
        String categoria,
        StatusChamado status,
        Prioridade prioridade,
        String solicitante,
        String tecnico,
        LocalDateTime dataAbertura,
        LocalDateTime dataAtualizacao
) {
}
