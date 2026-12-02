package com.stardewValley.jogo.infrastructure.enums;

import com.stardewValley.jogo.infrastructure.interfaces.Armazenavel;
import com.stardewValley.jogo.infrastructure.interfaces.Compravel;

/**
 * Representa os tipos de animais que podem ser comprados no rancho e criados na fazenda.
 * Implementa {@link Compravel} para compra do animal e {@link Armazenavel} para
 * comercialização do produto (drop) gerado por ele.
 */
public enum TipoAnimal implements Armazenavel, Compravel {

    /** Galinha: produz Ovo e é alojada em Galinheiro. */
    GALINHA ("Galinha",  800,  "Ovo",   100, CategoriaConstrucao.GALINHEIRO, false,false),

    /** Ovelha: produz Lã e é alojada em Celeiro. */
    OVELHA  ("Ovelha",  8000,  "Lã",    500, CategoriaConstrucao.CELEIRO,false,true ),

    /** Porco: produz Trufa e é alojado em Celeiro. */
    PORCO   ("Porco",   16000, "Trufa", 900, CategoriaConstrucao.CELEIRO,false,false ),

    /** Vaca: produz Leite e é alojada em Celeiro. */
    VACA    ("Vaca",    1500,  "Leite", 250, CategoriaConstrucao.CELEIRO, true,false );
    private final String nomeAnimal;
    private final int precoCompra;
    private final String drop;
    private final int valorDrop;
    private final CategoriaConstrucao construcaoCompativel;
    private final boolean exigeBalde;
    private final boolean exigeTesoura;

    TipoAnimal(String nomeAnimal, int precoCompra, String drop, int valorDrop, CategoriaConstrucao construcaoCompativel, boolean exigeBalde, boolean exigeTesoura) {
        this.nomeAnimal = nomeAnimal;
        this.precoCompra = precoCompra;
        this.drop = drop;
        this.valorDrop = valorDrop;
        this.construcaoCompativel = construcaoCompativel;
        this.exigeBalde = exigeBalde;
        this.exigeTesoura = exigeTesoura;
    }

    /**
     * Nome do animal (ex: "Galinha"), usado ao comprar no Rancho e ao
     * listar os animais da fazenda.
     */
    public String getNomeAnimal() {
        return nomeAnimal;
    }

    /**
     * Nome exibido quando este TipoAnimal é tratado como Armazenavel,
     * ou seja, na hora de vender o drop no Armazém. Retorna o nome do
     * drop (ex: "Ovo"), não o nome do animal.
     */
    @Override
    public String getNome() {
        return drop;
    }

    @Override
    public int getValorVenda() {
        return valorDrop;
    }

    public int getPrecoCompra() {
        return precoCompra;
    }
    public String getDrop() {
        return drop;
    }
    public int getValorDrop() {
        return valorDrop;
    }

    public CategoriaConstrucao getConstrucaoCompativel() {
        return construcaoCompativel;
    }

    public boolean isExigeBalde() {
        return exigeBalde;
    }

    public boolean isExigeTesoura() {
        return exigeTesoura;
    }
}