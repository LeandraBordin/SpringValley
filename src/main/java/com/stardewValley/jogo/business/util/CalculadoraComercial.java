package com.stardewValley.jogo.business.util;

import com.stardewValley.jogo.infrastructure.interfaces.Compravel;
/**
 * Classe utilitária responsável por realizar cálculos comerciais relacionados
 * à compra de itens no jogo.
 */
public final class CalculadoraComercial {

    private CalculadoraComercial() {}

    /**
     * Calcula o valor total da compra de um item com base em seu preço unitário
     * e na quantidade informada.
     *
     * @param <T>        tipo do item que implementa {@link Compravel}
     * @param item       item a ser comprado
     * @param quantidade quantidade desejada (deve ser maior que zero)
     * @return valor total da compra em moedas do jogo
     * @throws IllegalArgumentException se o item for nulo ou a quantidade for menor ou igual a zero
     */
    public static <T extends Compravel> int calcularTotalCompra(T item, int quantidade) {
        if (item == null || quantidade <= 0) {
            throw new IllegalArgumentException("Item ou quantidade inválida.");
        }
        return item.getPrecoCompra() * quantidade;
    }
}