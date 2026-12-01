package com.stardewValley.jogo.infrastructure.entity;

import com.stardewValley.jogo.infrastructure.interfaces.Armazenavel;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidade que representa um item agrupado no estoque da fazenda
 * (como plantas colhidas ou drops de animais), armazenando seu nome,
 * valor unitário de venda e quantidade disponível.
 */
@Entity
public class ItemEstoque implements Serializable, Armazenavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private int valorVenda;
    private int quantidade;

    public ItemEstoque() {}

    public ItemEstoque(String nome, int valorVenda, int quantidade) {
        this.nome = nome;
        this.valorVenda = valorVenda;
        this.quantidade = quantidade;
    }


    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getValorVenda() {
        return valorVenda;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ItemEstoque that = (ItemEstoque) o;
        return valorVenda == that.valorVenda && quantidade == that.quantidade && Objects.equals(id, that.id) && Objects.equals(nome, that.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome, valorVenda, quantidade);
    }
}