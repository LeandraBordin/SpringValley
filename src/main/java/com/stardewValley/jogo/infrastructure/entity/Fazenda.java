package com.stardewValley.jogo.infrastructure.entity;

import com.stardewValley.jogo.infrastructure.enums.Estacoes;
import com.stardewValley.jogo.infrastructure.enums.NivelFazenda;
import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.*;

/**
 * Entidade que representa a fazenda pertencente ao jogador.
 * Gerencia o calendário (dia, total de dias e estação), as plantações ativas,
 * o estoque de sementes e itens colhidos, as construções e o nível de expansão.
 */
@Entity
public class Fazenda implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nome")
    private String nome;
    @Enumerated(EnumType.STRING)
    private Estacoes estacao;
    private int dia;
    private int totalDias;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "fazenda_id")
    private List<Planta> plantasPlantadas;
    @ElementCollection
    @CollectionTable(
            name = "fazenda_sementes",
            joinColumns = @JoinColumn(name = "fazenda_id")
    )
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "tipo_planta")
    @Column(name = "quantidade", nullable = false)
    private Map<TipoPlanta, Integer> estoqueSementes = new EnumMap<>(TipoPlanta.class);
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "fazenda_id")
    private List<ItemEstoque> estoque;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "fazenda_id")
    private List <Construcao> construcoes;
    @Enumerated(EnumType.STRING)
    private NivelFazenda nivel;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private Boolean temBalde = false;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private Boolean temTesoura = false;
    public Fazenda(String nome) {
        setNome(nome);
        setEstacao(Estacoes.PRIMAVERA);
        setDia(1);
        setTotalDias(1);
        setPlantasPlantadas(new ArrayList<>());
        setEstoqueSementes(new EnumMap<>(TipoPlanta.class));
        setEstoque(new ArrayList<>());
        setConstrucoes(new ArrayList<>());
        setNivel(NivelFazenda.NIVEL_1);
    }

    public Fazenda() {

    }
    /**
     * Avança um dia no crescimento de todas as plantas cultivadas na fazenda.
     */
    public void passarDiaCrescimentoPlantas(){
        for (Planta planta : plantasPlantadas){
            planta.passarDiaCrescimento();
        }
    }
    /**
     * Avança um dia para todos os animais alojados nas construções da fazenda.
     */
    public void passarDiaAnimais() {
        for (Construcao construcao : construcoes) {
            boolean semAquecimento = this.estacao == Estacoes.INVERNO
                    && !construcao.isAquecedorInstalado();

            for (Animal animal : construcao.getAnimais()) {
                if (semAquecimento) {
                    animal.passarDiaSemProducao();
                } else {
                    animal.passarDia();
                }
            }
        }
    }
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da fazenda não pode ser vazio.");
        }
        this.nome = nome;
    }

    public Estacoes getEstacao() {
        return estacao;
    }

    public void setEstacao(Estacoes estacao) {
        this.estacao = estacao;
    }

    public int getDia() {
        return dia;
    }

    public void setDia(int dia) {
        if(dia < 0){
            throw new IllegalArgumentException("dia da Fazenda não pode ser negativo");
        }
        this.dia = dia;
    }

    public List<ItemEstoque> getEstoque() {
        return estoque;
    }

    public void setEstoque(List<ItemEstoque> estoque) {
        this.estoque = estoque;
    }

    public Long getId() {
        return id;
    }

    public List<Construcao> getConstrucoes() {
        return construcoes;
    }

    public void setConstrucoes(List<Construcao> construcoes) {
        this.construcoes = construcoes;
    }
    /**
     * Adiciona uma nova construção à fazenda.
     *
     * @param construcao construção a ser adicionada
     */
    public void adicionarConstrucao(Construcao construcao){
        construcoes.add(construcao);
    }
    /**
     * Avança um dia na fazenda, atualizando o calendário, trocando de estação
     * ao ultrapassar o dia 28 e progredindo o crescimento de plantas e animais.
     *
     * @return quantidade de plantas que morreram devido à mudança de estação
     */
    public int passarDia() {
        this.dia++;
        this.totalDias++;
        int plantasMortas = 0;

        if (this.dia > 28) {
            this.dia = 1;
            plantasMortas = passarEstacao();
        }

        passarDiaCrescimentoPlantas();
        passarDiaAnimais();

        return plantasMortas;
    }
    /**
     * Avança para a próxima estação do ciclo anual e remove as plantas
     * incompatíveis com a nova estação.
     *
     * @return quantidade de plantas removidas por incompatibilidade sazonal
     */
    public int passarEstacao() {
        Estacoes[] estacoes = Estacoes.values();
        int proximoIndice = (this.estacao.ordinal() + 1) % estacoes.length;
        this.estacao = estacoes[proximoIndice];

        int tamanhoAntes = plantasPlantadas.size();
        plantasPlantadas.removeIf(planta -> !planta.getTipo().getEstacao().contains(this.estacao));

        return tamanhoAntes - plantasPlantadas.size();
    }

    public List<Planta> getPlantasPlantadas() {
        return plantasPlantadas;
    }

    public void setPlantasPlantadas(List<Planta> plantasPlantadas) {
        this.plantasPlantadas = plantasPlantadas;
    }

    public void plantarPlanta(Planta planta){
        plantasPlantadas.add(planta);
    }

    public void removerPlanta(Planta planta){
        plantasPlantadas.remove(planta);
    }
    /**
     * Adiciona uma quantidade de sementes de determinado tipo ao estoque de sementes.
     *
     * @param tipoPlanta tipo da semente
     * @param quantidade quantidade a adicionar (valores menores ou iguais a zero são ignorados)
     */
    public void adicionarSementeEstoque(TipoPlanta tipoPlanta, int quantidade) {
        if (tipoPlanta == null || quantidade <= 0) return;
        estoqueSementes.merge(tipoPlanta, quantidade, Integer::sum);
    }
    /**
     * Consome uma unidade da semente especificada do estoque.
     * Remove a entrada do mapa caso a quantidade chegue a zero.
     *
     * @param tipoPlanta tipo da semente a ser removida
     */
    public void removerSementeEstoque(TipoPlanta tipoPlanta) {
        if (tipoPlanta == null || estoqueSementes == null) return;
        int atual = estoqueSementes.getOrDefault(tipoPlanta, 0);
        if (atual <= 1) {
            estoqueSementes.remove(tipoPlanta);
        } else {
            estoqueSementes.put(tipoPlanta, atual - 1);
        }
    }

    public Map<TipoPlanta, Integer> getEstoqueSementes() {
        return estoqueSementes;
    }

    public void setEstoqueSementes(Map<TipoPlanta, Integer> estoqueSementes) {
        this.estoqueSementes = estoqueSementes;
    }

    public NivelFazenda getNivel() {
        return nivel;
    }

    public void setNivel(NivelFazenda nivel) {
        this.nivel = nivel;
    }


    public void setTotalDias(int totalDias) {
        if(totalDias < 0){
            throw new IllegalArgumentException("total de dias da Fazenda não pode ser negativo");
        }
        this.totalDias = totalDias;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isTemTesoura() {
        return Boolean.TRUE.equals(temTesoura);
    }

    public void setTemTesoura(boolean temTesoura) {
        this.temTesoura = temTesoura;
    }

    public boolean isTemBalde() {
        return Boolean.TRUE.equals(temBalde);
    }

    public void setTemBalde(boolean temBalde) {
        this.temBalde = temBalde;
    }

    @Override
    public String toString() {
        return "Fazenda{" +
                "nome='" + nome + '\'' +
                ", estacao=" + estacao +
                ", dia=" + dia +
                ", totalDias=" + totalDias +
                ", plantasPlantadas=" + plantasPlantadas +
                ", estoqueSementes=" + estoqueSementes +
                ", estoque=" + estoque +
                ", construcoes=" + construcoes +
                ", nivel=" + nivel +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Fazenda fazenda = (Fazenda) o;
        return dia == fazenda.dia && totalDias == fazenda.totalDias && Objects.equals(id, fazenda.id) && Objects.equals(nome, fazenda.nome) && estacao == fazenda.estacao && Objects.equals(plantasPlantadas, fazenda.plantasPlantadas) && Objects.equals(estoqueSementes, fazenda.estoqueSementes) && Objects.equals(estoque, fazenda.estoque) && Objects.equals(construcoes, fazenda.construcoes) && nivel == fazenda.nivel;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome, estacao, dia, totalDias, plantasPlantadas, estoqueSementes, estoque, construcoes, nivel);
    }

}
