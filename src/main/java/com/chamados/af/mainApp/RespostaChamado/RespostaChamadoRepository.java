
package com.chamados.af.mainApp.RespostaChamado;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RespostaChamadoRepository extends JpaRepository<RespostaChamados, Long> {

    List<RespostaChamados> findByChamadoId(Long chamadoId);
}
