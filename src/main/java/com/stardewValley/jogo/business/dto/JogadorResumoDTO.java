package com.stardewValley.jogo.business.dto;
/**
 * Objeto de transferência de dados (DTO) que representa um resumo das informações
 * de um jogador e de sua fazenda, utilizado principalmente na listagem de saves.
 */
public class JogadorResumoDTO {
    private Long id;
    private String nome;
    private int dinheiro;
    private Long fazendaId;
    private String nomeFazenda;
    /**
     * Cria uma nova instância de {@link JogadorResumoDTO}.
     *
     * @param id          identificador único do jogador
     * @param nome        nome do jogador
     * @param dinheiro    saldo atual do jogador em moedas do jogo
     * @param fazendaId   identificador único da fazenda associada
     * @param nomeFazenda nome da fazenda associada
     */
    public JogadorResumoDTO(Long id, String nome, int dinheiro, Long fazendaId, String nomeFazenda) {
        this.id = id;
        this.nome = nome;
        this.dinheiro = dinheiro;
        this.fazendaId = fazendaId;
        this.nomeFazenda = nomeFazenda;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getDinheiro() {
        return dinheiro;
    }

    public Long getFazendaId() {
        return fazendaId;
    }

    public String getNomeFazenda() {
        return nomeFazenda;
    }
}
