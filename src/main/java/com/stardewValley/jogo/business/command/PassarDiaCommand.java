package com.stardewValley.jogo.business.command;

import com.stardewValley.jogo.business.facade.JogoFacade;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
/**
 * Comando responsável por encapsular a ação de passar o dia na fazenda do jogador
 * através da {@link JogoFacade}.
 */
public class PassarDiaCommand implements Comando {
    private final JogoFacade jogoFacade;
    private final Jogador jogador;
    private int plantasMortas;
    /**
     * Cria uma nova instância de {@link PassarDiaCommand}.
     *
     * @param jogoFacade fachada do jogo utilizada para avançar o dia
     * @param jogador    jogador ativo no ciclo diário
     */
    public PassarDiaCommand(JogoFacade jogoFacade, Jogador jogador) {
        this.jogoFacade = jogoFacade;
        this.jogador = jogador;
    }
    /**
     * Executa a transição para o próximo dia e armazena a quantidade de plantas que morreram.
     */
    @Override
    public void executar() {
        this.plantasMortas = jogoFacade.passarDia(jogador);
    }
    /**
     * Retorna a quantidade de plantas que morreram na última execução do comando.
     *
     * @return total de plantas mortas na virada do dia
     */
    public int getPlantasMortas() {
        return plantasMortas;
    }
}