package com.stardewValley.jogo.infrastructure.entity;

import com.stardewValley.jogo.infrastructure.enums.TipoConstrucao;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidade que representa uma construção edificada na fazenda para alojar animais,
 * como galinheiros e celeiros em seus diferentes níveis.
 */
@Entity
public class Construcao implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoConstrucao tipo;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "construcao_id")
    private List<Animal> animais;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private Boolean aquecedorInstalado = false;
    public Boolean isAquecedorInstalado() {
        return aquecedorInstalado;
    }
    public void setAquecedorInstalado(boolean aquecedorInstalado) {
        this.aquecedorInstalado = aquecedorInstalado;
    }
    public Construcao(TipoConstrucao tipo) {
        this.tipo = tipo;
        this.animais = new ArrayList<>();
    }

    public Construcao() {

    }
    public void adicionarAnimal(Animal animal) {
        if (animais.size() >= tipo.getCapacidade()) {
            throw new IllegalStateException(tipo.getNome() + " está cheio! Capacidade: " + tipo.getCapacidade());
        }
        animais.add(animal);
    }


    public TipoConstrucao getTipo() { return tipo; }
    public void setTipo(TipoConstrucao tipo) { this.tipo = tipo; }
    public List<Animal> getAnimais() { return animais; }

    @Override
    public String toString() {
        return "Construcao{" +
                "tipo=" + tipo +
                ", animais=" + animais +
                '}';
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Construcao that = (Construcao) o;
        return Objects.equals(id, that.id) && tipo == that.tipo && Objects.equals(animais, that.animais);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tipo, animais);
    }
}