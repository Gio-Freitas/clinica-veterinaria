package com.clinica.dominio.modelo;

import com.clinica.dominio.excecao.VeterinarioIndisponivelException;

public class Veterinario {

    private Long id;
    private final String nome;
    private final String crmv;
    private final String especialidade;
    private boolean disponivel;

    public Veterinario(Long id, String nome, String crmv, String especialidade) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do veterinário não pode ser nulo ou vazio.");
        }
        if (crmv == null || crmv.isBlank()) {
            throw new IllegalArgumentException("CRMV não pode ser nulo ou vazio.");
        }
        this.id = id;
        this.nome = nome;
        this.crmv = crmv;
        this.especialidade = especialidade;
        this.disponivel = true;
    }

    public boolean estaDisponivel() {
        return this.disponivel;
    }

    public void ocupar() {
        if (!this.disponivel) {
            throw new VeterinarioIndisponivelException(
                "Veterinário " + nome + " está OCUPADO e não pode ser alocado.");
        }
        this.disponivel = false;
    }

    public void liberar() {
        this.disponivel = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getCrmv() {
        return crmv;
    }

    public String getEspecialidade() {
        return especialidade;
    }
}
