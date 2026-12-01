package com.stardewValley.jogo.infrastructure.entity;

import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import com.stardewValley.jogo.infrastructure.interfaces.Armazenavel;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;
/**
 * Entidade que representa uma planta cultivada na fazenda.
 * Controla o progresso de crescimento em dias, a prontidão para colheita
 * e o estado de regeneração para plantas com múltiplas colheitas.
 */
@Entity
public class Planta implements Serializable, Armazenavel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoPlanta tipo;
    private int diasCrescimento;
    private boolean regenerando;

    public Planta(TipoPlanta tipo) {
        this.tipo = tipo;
        this.diasCrescimento = 0;
        this.regenerando = false;
    }

    public Planta() {

    }

    public void passarDiaCrescimento() {
        diasCrescimento++;
    }

    /**
     * Verifica se a planta atingiu o tempo necessário para ser colhida,
     * considerando o ciclo inicial ou o ciclo de recrescimento.
     *
     * @return {@code true} se estiver pronta para colheita, {@code false} caso contrário
     */
    public boolean prontoParaColheita() {
        int limite = regenerando
                ? tipo.getDiasRecresce()
                : tipo.getDiasCrescimento();
        return diasCrescimento >= limite;
    }
    /**
     * Realiza a colheita da planta caso ela esteja pronta.
     * Se o tipo possuir recrescimento, reinicia o contador de dias e ativa o modo de regeneração.
     *
     * @return {@code true} se a colheita foi realizada, {@code false} se ainda não estiver pronta
     */
    public boolean colher() {
        if (!prontoParaColheita()) return false;

        if (tipo.temRecrescimento()) {
            diasCrescimento = 0;
            regenerando = true;
        }
        return true;
    }

    public TipoPlanta getTipo() { return tipo; }
    @Override
    public String getNome() { return tipo.getNome(); }

    @Override
    public int getValorVenda() { return tipo.getPrecoVenda(); }

    @Override
    public String toString() {
        return "Planta{tipo=" + tipo +
                ", diasCrescimento=" + diasCrescimento +
                ", regenerando=" + regenerando + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Planta planta = (Planta) o;
        return diasCrescimento == planta.diasCrescimento && regenerando == planta.regenerando && Objects.equals(id, planta.id) && tipo == planta.tipo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tipo, diasCrescimento, regenerando);
    }
}
