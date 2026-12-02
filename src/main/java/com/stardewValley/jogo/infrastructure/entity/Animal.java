package com.stardewValley.jogo.infrastructure.entity;

import com.stardewValley.jogo.infrastructure.enums.TipoAnimal;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidade que representa um animal criado em uma construção da fazenda.
 * Controla o tempo de vida em dias, a transição para a fase adulta e a
 * disponibilidade diária de produção do seu drop.
 */
@Entity
public class Animal implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoAnimal tipoAnimal;
    @Column(name = "dias")
    private Integer dias;

    private boolean adulto;
    private boolean dropDisponivel;

    public Animal() {
    }

    public Animal(TipoAnimal tipoAnimal) {
        this.tipoAnimal = tipoAnimal;
        this.dias = 1;
        this.adulto = false;
        this.dropDisponivel = false;
    }

    public void passarDia() {
        dias++;
        if (!adulto && dias >= 5) {
            adulto = true;
        }
        if (adulto && !dropDisponivel) {
            dropDisponivel = true;
        }
    }

    public void passarDiaSemProducao() {
        dias++;
        if (!adulto && dias >= 5) {
            adulto = true;
        }
    }

    public void coletarDrop() {
        dropDisponivel = false;
    }

    public TipoAnimal getTipoAnimal() {
        return tipoAnimal;
    }

    public boolean isAdulto() {
        return adulto;
    }


    public boolean isDropDisponivel() {
        return dropDisponivel;
    }


    @Override
    public String toString() {
        return "Animal{" +
                "tipoAnimal=" + tipoAnimal +
                ", dias=" + dias +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Animal animal = (Animal) o;
        return adulto == animal.adulto && dropDisponivel == animal.dropDisponivel && Objects.equals(id, animal.id) && tipoAnimal == animal.tipoAnimal && Objects.equals(dias, animal.dias);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tipoAnimal, dias, adulto, dropDisponivel);
    }
}
