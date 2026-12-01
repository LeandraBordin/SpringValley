package com.stardewValley.jogo.business.dto;
/**
 * Objeto de transferência de dados (DTO) contendo as informações necessárias
 * para a criação de um novo jogador e sua respectiva fazenda.
 */
public class CriarJogadorDTO {
    private String nomeJogador;
    private String nomeFazenda;
    /**
     * Cria uma nova instância de {@link CriarJogadorDTO}.
     *
     * @param nomeJogador nome escolhido para o jogador
     * @param nomeFazenda nome escolhido para a fazenda
     */
    public CriarJogadorDTO(String nomeJogador, String nomeFazenda) {
        this.nomeJogador = nomeJogador;
        this.nomeFazenda = nomeFazenda;
    }

    public String getNomeJogador() {
        return nomeJogador;
    }

    public String getNomeFazenda() {
        return nomeFazenda;
    }
}
