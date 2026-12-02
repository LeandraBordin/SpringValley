package com.stardewValley.jogo.infrastructure.enums;
/**
 * Representa os itens especiais disponíveis para compra no rancho,
 * contendo seu nome de exibição, preço e descrição de uso.
 */
public enum ItemRancho {
    BALDE("Balde", 150, "Necessario para coletar leite"),
    TESOURA("Tesoura", 200, "Necessaria para coletar la"),
    AQUECEDOR("Aquecedor", 400, "Mantem os animais produzindo no inverno");

    private final String nome;
    private final int preco;
    private final String descricao;

    ItemRancho(String nome, int preco, String descricao) {
        this.nome = nome;
        this.preco = preco;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public int getPreco() {
        return preco;
    }

    public String getDescricao() {
        return descricao;
    }
}