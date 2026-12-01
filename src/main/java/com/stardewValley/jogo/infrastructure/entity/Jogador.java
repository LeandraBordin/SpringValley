package com.stardewValley.jogo.infrastructure.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;
/**
 * Entidade principal que representa um jogador (save) do jogo.
 * Gerencia o nome, o saldo em moedas e a {@link Fazenda} associada,
 * atuando como raiz de persistência do estado da partida.
 */
@Entity
public class Jogador implements Serializable, Comparable<Jogador> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private int dinheiro;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "fazenda_id")
    private Fazenda fazenda;


    public Jogador(String nome,String nomeFazenda) {
        setNome(nome);
       setDinheiro(500);
       setFazenda(new Fazenda(nomeFazenda));
    }

    public Jogador() {

    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do jogador não pode ser vazio.");
        }
        this.nome = nome;
    }

    public int getDinheiro() {
        return dinheiro;
    }

    public void setDinheiro(int dinheiro) {
        if (dinheiro < 0){
            throw new IllegalArgumentException("Saldo do jogador não pode ser negativo");
        }
            this.dinheiro = dinheiro;
    }

    public Fazenda getFazenda() {
        return fazenda;
    }

    public void setFazenda(Fazenda fazenda) {
        if (fazenda == null) {
            throw new IllegalArgumentException("O jogador deve possuir uma fazenda válida.");
        }
        this.fazenda = fazenda;
    }
    /**
     * Credita um valor positivo ao saldo do jogador.
     *
     * @param valor quantia a ser adicionada
     * @throws IllegalArgumentException se o valor for menor ou igual a zero
     */
    public void adicionarDinheiro(int valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor recebido deve ser maior que zero.");
        }
        this.dinheiro += valor;
    }
    /**
     * Debita um valor positivo do saldo do jogador caso haja saldo suficiente.
     *
     * @param valor quantia a ser descontada
     * @throws IllegalArgumentException se o valor for menor ou igual a zero
     * @throws IllegalStateException    se o saldo atual for insuficiente
     */
    public void descontarDinheiro(int valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor a descontar deve ser maior que zero.");
        }
        if (this.dinheiro < valor) {
            throw new IllegalStateException("Saldo insuficiente para realizar a operação.");
        }
        this.dinheiro -= valor;
    }

    public Long getId() {
        return id;
    }


    @Override
    public String toString() {
        return "Jogador{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", dinheiro=" + dinheiro +
                ", fazenda=" + fazenda +
                '}';
    }
    @Override
    public int compareTo(Jogador o) {
        return this.nome.compareTo(o.nome);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Jogador jogador = (Jogador) o;
        return dinheiro == jogador.dinheiro && Objects.equals(id, jogador.id) && Objects.equals(nome, jogador.nome) && Objects.equals(fazenda, jogador.fazenda);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome, dinheiro, fazenda);
    }
}
