
package com.chamados.af.mainApp.RespostaChamado;


import com.chamados.af.mainApp.Chamado.Chamados;
import com.chamados.af.user.AppUser;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "respostas_chamado")
public class RespostaChamados {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String mensagem;

    @ManyToOne
    @JoinColumn(name = "chamado_id")
    private Chamados chamado;

    @ManyToOne
    @JoinColumn(name = "autor_id")
    private AppUser autor;

    private LocalDateTime dataResposta;

    public RespostaChamados() {
    }

    public Long getId() {
        return id;
    }

    public String getMensagem() {
        return mensagem;
    }

    public Chamados getChamado() {
        return chamado;
    }

    public AppUser getAutor() {
        return autor;
    }

    public LocalDateTime getDataResposta() {
        return dataResposta;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public void setChamado(Chamados chamado) {
        this.chamado = chamado;
    }

    public void setAutor(AppUser autor) {
        this.autor = autor;
    }

    public void setDataResposta(LocalDateTime dataResposta) {
        this.dataResposta = dataResposta;
    }
}