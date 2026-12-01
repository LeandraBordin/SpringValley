package com.stardewValley.jogo.business.command;


import com.stardewValley.jogo.business.FazendaService;
import com.stardewValley.jogo.business.facade.JogoFacade;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
/**
 * Comando responsável por encapsular a ação de colher todas as plantas maduras
 * da fazenda do jogador através da {@link JogoFacade}.
 */
public class ColherTudoCommand implements Comando {

    private final JogoFacade jogoFacade;
    private final Jogador jogador;
    private FazendaService.ResumoColheita ultimoResumo;
    /**
     * Cria uma nova instância de {@link ColherTudoCommand}.
     *
     * @param jogoFacade fachada do jogo utilizada para executar a colheita
     * @param jogador    jogador cuja fazenda terá as plantas colhidas
     */
    public ColherTudoCommand(JogoFacade jogoFacade, Jogador jogador) {
        this.jogoFacade = jogoFacade;
        this.jogador = jogador;
    }
    /**
     * Executa a colheita em massa na fazenda do jogador e armazena o resumo resultante.
     */
    @Override
    public void executar() {
        this.ultimoResumo = jogoFacade.colherTudo(jogador);
    }
    /**
     * Retorna o resumo da última colheita executada por este comando.
     *
     * @return {@link FazendaService.ResumoColheita} da última execução, ou {@code null} se ainda não executado
     */
    public FazendaService.ResumoColheita getUltimoResumo() {
        return ultimoResumo;
    }
}