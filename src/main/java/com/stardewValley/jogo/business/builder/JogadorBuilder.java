package com.stardewValley.jogo.business.builder;

import com.stardewValley.jogo.infrastructure.entity.Fazenda;
import com.stardewValley.jogo.infrastructure.entity.Jogador;

public class JogadorBuilder {
    private String nome;
    private String nomeFazenda;
    private Fazenda fazenda;
    private int dinheiro = 500;

    public JogadorBuilder Nome(String nome) {
        this.nome = nome;
        return this;
    }

    public JogadorBuilder Fazenda(String nomeFazenda) {
        this.nomeFazenda = nomeFazenda;
        return this;
    }

    public Jogador build() {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do jogador não pode ser vazio.");
        }
        Fazenda fazendaFinal = (fazenda != null) ? fazenda : new Fazenda(nomeFazenda);
        Jogador jogador = new Jogador(nome, fazendaFinal.getNome());
        if (fazenda != null) {
            jogador.setFazenda(fazendaFinal);
        }
        jogador.setDinheiro(dinheiro);
        return jogador;
    }
}