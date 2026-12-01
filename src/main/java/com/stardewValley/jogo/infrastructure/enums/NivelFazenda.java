package com.stardewValley.jogo.infrastructure.enums;

/**
 * Representa os níveis de evolução da fazenda, definindo suas dimensões
 * de plantio, capacidade total de cultivo e custo de aprimoramento.
 */
public enum NivelFazenda {

    /** Nível inicial da fazenda (5x5, capacidade para 25 plantas). */
    NIVEL_1 (1, 5,  5,  0),

    /** Segundo nível da fazenda (8x8, capacidade para 64 plantas). */
    NIVEL_2 (2, 8,  8,  10000),

    /** Terceiro nível da fazenda (12x12, capacidade para 144 plantas). */
    NIVEL_3 (3, 12, 12, 16000),

    /** Quarto nível da fazenda (16x16, capacidade para 256 plantas). */
    NIVEL_4 (4, 16, 16, 24000),

    /** Nível máximo da fazenda (20x20, capacidade para 400 plantas). */
    NIVEL_5 (5, 20, 20, 30000);
    private int nivel;
    private int largura;
    private int altura;
    private int valorUpgrade;

    NivelFazenda(int nivel, int largura, int altura, int valorUpgrade) {
        this.nivel = nivel;
        this.largura = largura;
        this.altura = altura;
        this.valorUpgrade = valorUpgrade;
    }

    public int getNivel() {
        return nivel;
    }

    public int getLargura() {
        return largura;
    }

    public int getAltura() {
        return altura;
    }

    public int getValorUpgrade() {
        return valorUpgrade;
    }

    public int getCapacidade(){
        return largura * altura;
    }
}
