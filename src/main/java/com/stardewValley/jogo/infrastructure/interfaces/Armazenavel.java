package com.stardewValley.jogo.infrastructure.interfaces;

/**
 * Contrato para itens ou recursos do jogo que podem ser guardados no inventário
 * ou vendidos pelo jogador.
 */
public interface Armazenavel {
    String getNome();
    int getValorVenda();
}
