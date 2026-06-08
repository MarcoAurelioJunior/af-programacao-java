
package com.chamados.af.mainApp.Chamado;

import com.chamados.af.user.Prioridade;

public record ChamadoRequest(
        String titulo,
        String descricao,
        Long categoriaId,
        Prioridade prioridade
) {
}