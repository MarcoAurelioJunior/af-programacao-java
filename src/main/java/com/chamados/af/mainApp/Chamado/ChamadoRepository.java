
package com.chamados.af.mainApp.Chamado;

import com.chamados.af.user.AppUser;
import com.chamados.af.user.StatusChamado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoRepository extends JpaRepository<Chamados, Long> {

    List<Chamados> findBySolicitante(AppUser solicitante);

    List<Chamados> findByStatus(StatusChamado status);

    List<Chamados> findByCategoriaId(Long categoriaId);
}