package com.stardewValley.jogo.infrastructure.enums;

/**
 * Representa os tipos de construções que podem ser edificadas ou aprimoradas
 * na fazenda, definindo nome, capacidade de animais, custo e categoria.
 */
public enum TipoConstrucao {

    /** Celeiro básico com capacidade para 4 animais. */
    CELEIRO("Celeiro", 4, 6000, CategoriaConstrucao.CELEIRO),

    /** Celeiro grande com capacidade para 8 animais. */
    CELEIRO_GRANDE("Celeiro Grande", 8, 12000, CategoriaConstrucao.CELEIRO),

    /** Celeiro de luxo com capacidade para 12 animais. */
    CELEIRO_LUXO("Celeiro de Luxo", 12, 25000, CategoriaConstrucao.CELEIRO),

    /** Galinheiro básico com capacidade para 4 animais. */
    GALINHEIRO("Galinheiro", 4, 4000, CategoriaConstrucao.GALINHEIRO),

    /** Galinheiro grande com capacidade para 8 animais. */
    GALINHEIRO_GRANDE("Galinheiro Grande", 8, 10000, CategoriaConstrucao.GALINHEIRO),

    /** Galinheiro de luxo com capacidade para 12 animais. */
    GALINHEIRO_LUXO("Galinheiro de Luxo", 12, 20000, CategoriaConstrucao.GALINHEIRO);
    private final String nome;
    private final int capacidade;
    private final int valor;
    private final CategoriaConstrucao categoriaCompativel;

    TipoConstrucao(String nome, int capacidade, int valor, CategoriaConstrucao categoriaCompativel) {
        this.nome = nome;
        this.capacidade = capacidade;
        this.valor = valor;
        this.categoriaCompativel = categoriaCompativel;
    }
    
    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public int getValor() {
        return valor;
    }

    public CategoriaConstrucao getCategoriaCompativel() {
        return categoriaCompativel;
    }
}
