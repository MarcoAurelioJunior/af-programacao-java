
package com.chamados.af.mainApp.Categoria;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private boolean active = true;

    public Categoria() {
    }

    public Categoria(String nome) {
        this.nome = nome;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public boolean isActive() {
        return active;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}