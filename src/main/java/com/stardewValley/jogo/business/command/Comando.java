package com.stardewValley.jogo.business.command;
/**
 * Interface funcional que representa um comando executável no jogo,
 * seguindo o padrão de projeto Command.
 */
@FunctionalInterface
public interface Comando {
    /**
     * Executa a ação encapsulada pelo comando.
     */
    void executar();
}