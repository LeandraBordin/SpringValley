package com.stardewValley.jogo.business;

import com.stardewValley.jogo.business.factory.PlantaFactory;
import com.stardewValley.jogo.infrastructure.entity.*;
import com.stardewValley.jogo.infrastructure.enums.Estacoes;
import com.stardewValley.jogo.infrastructure.enums.NivelFazenda;
import com.stardewValley.jogo.infrastructure.enums.TipoAnimal;
import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import com.stardewValley.jogo.infrastructure.repository.JogadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
/**
 * Serviço responsável pelas regras de negócio da Fazenda,
 * abrangendo plantio, colheita em massa, coleta de drops de animais
 * e aprimoramento do nível de expansão da fazenda.
 */
@Service
public class FazendaService {

    @Autowired
    private JogadorRepository jogadorRepository;
    @Autowired
    private PlantaFactory plantaFactory;
    /**
     * Consolida os resultados de uma operação de colheita em massa.
     */
    public static class ResumoColheita {
        private final int quantidadeColhida;
        private final int valorEstimadoTotal;
        /**
         * Cria um resumo de colheita.
         *
         * @param quantidadeColhida  total de plantas colhidas
         * @param valorEstimadoTotal soma dos valores de venda das plantas colhidas
         */
        public ResumoColheita(int quantidadeColhida, int valorEstimadoTotal) {
            this.quantidadeColhida = quantidadeColhida;
            this.valorEstimadoTotal = valorEstimadoTotal;
        }

        public int getQuantidadeColhida() {
            return quantidadeColhida;
        }

        public int getValorEstimadoTotal() {
            return valorEstimadoTotal;
        }
    }
    /**
     * Planta sementes na fazenda respeitando a estação atual, o limite de capacidade
     * da fazenda e a quantidade de sementes disponíveis no estoque.
     *
     * @param jogador    jogador que realiza o plantio
     * @param tipoPlanta tipo da planta a ser cultivada
     * @param quantidade quantidade desejada para plantio
     * @return quantidade efetivamente plantada
     * @throws IllegalStateException se a estação for incompatível, não houver espaço livre ou não houver sementes
     */
    @Transactional
    public int plantar(Jogador jogador, TipoPlanta tipoPlanta, int quantidade) {
        Fazenda fazenda = jogador.getFazenda();

        if (!tipoPlanta.getEstacao().contains(fazenda.getEstacao())) {
            throw new IllegalStateException("Essa planta não pode ser plantada na estação atual: " + fazenda.getEstacao());
        }

        int espacoLivre = fazenda.getNivel().getCapacidade() - fazenda.getPlantasPlantadas().size();
        if (espacoLivre <= 0) {
            throw new IllegalStateException("Limite máximo de plantação atingido!");
        }

        int sementesDisponiveis = fazenda.getEstoqueSementes().getOrDefault(tipoPlanta, 0);

        if (sementesDisponiveis <= 0) {
            throw new IllegalStateException("Você não possui sementes de " + tipoPlanta.getNome() + " no estoque.");
        }

        int qtdParaPlantar = Math.min(quantidade, Math.min(espacoLivre, sementesDisponiveis));

        for (int i = 0; i < qtdParaPlantar; i++) {
            Planta novaPlanta = plantaFactory.criarPlanta(tipoPlanta, fazenda.getEstacao());
            fazenda.plantarPlanta(novaPlanta);
            fazenda.removerSementeEstoque(tipoPlanta);
        }

        jogadorRepository.save(jogador);
        return qtdParaPlantar;
    }
    /**
     * Colhe todas as plantas maduras e compatíveis com a estação atual,
     * adicionando os produtos ao estoque e removendo as plantas sem recrescimento.
     *
     * @param jogador jogador que realiza a colheita
     * @return {@link ResumoColheita} contendo a quantidade colhida e o valor estimado
     */
    @Transactional
    public ResumoColheita colherEmMassa(Jogador jogador) {
        Fazenda fazenda = jogador.getFazenda();

        List<Planta> maduras = fazenda.getPlantasPlantadas().stream()
                .filter(p -> p.prontoParaColheita() && p.getTipo().getEstacao().contains(fazenda.getEstacao()))
                .toList();

        if (maduras.isEmpty()) {
            return new ResumoColheita(0, 0);
        }

        int colhidas = 0;
        int valorTotal = 0;

        for (Planta planta : maduras) {
            if (planta.colher()) {
                adicionarAoEstoque(fazenda, planta.getNome(), planta.getValorVenda(), 1);
                valorTotal += planta.getValorVenda();
                colhidas++;

                if (!planta.getTipo().temRecrescimento()) {
                    fazenda.getPlantasPlantadas().remove(planta);
                }
            }
        }

        jogadorRepository.save(jogador);
        return new ResumoColheita(colhidas, valorTotal);
    }
    /**
     * Adiciona um item ao estoque da fazenda, incrementando a quantidade caso
     * já exista um registro com o mesmo nome.
     *
     * @param fazenda    fazenda de destino
     * @param nome       nome do item
     * @param valorVenda valor unitário de venda
     * @param quantidade quantidade a adicionar
     */
    private void adicionarAoEstoque(Fazenda fazenda, String nome, int valorVenda, int quantidade) {
        ItemEstoque itemExistente = fazenda.getEstoque().stream()
                .filter(item -> item.getNome().equals(nome))
                .findFirst()
                .orElse(null);

        if (itemExistente != null) {
            itemExistente.setQuantidade(itemExistente.getQuantidade() + quantidade);
        } else {
            fazenda.getEstoque().add(new ItemEstoque(nome, valorVenda, quantidade));
        }
    }
    /**
     * Coleta todos os drops disponíveis dos animais de uma construção específica
     * e os transfere para o estoque da fazenda.
     *
     * @param jogador         jogador proprietário da fazenda
     * @param construcaoParam construção cujos drops serão coletados
     * @return quantidade total de drops coletados
     */
    @Transactional
    public int coletarDrops(Jogador jogador, Construcao construcaoParam) {
        Fazenda fazenda = jogador.getFazenda();

        Construcao construcao = fazenda.getConstrucoes().stream()
                .filter(c -> c.getId() != null && c.getId().equals(construcaoParam.getId()))
                .findFirst()
                .orElse(construcaoParam);

        if (fazenda.getEstacao() == Estacoes.INVERNO && !construcao.isAquecedorInstalado()) {
            throw new IllegalStateException(
                    "Está inverno e essa construção não tem aquecedor. Os animais não produzem!");
        }

        int coletados = 0;
        String ferramentaFaltando = null;
        for (Animal animal : construcao.getAnimais()) {
            if (!animal.isDropDisponivel()) continue;

            if (faltaFerramenta(animal, fazenda)) {
                ferramentaFaltando = nomeFerramenta(animal.getTipoAnimal());
                continue;
            }

            String nomeDrop = animal.getTipoAnimal().getDrop();
            int valorDrop = animal.getTipoAnimal().getValorDrop();
            adicionarAoEstoque(fazenda, nomeDrop, valorDrop, 1);
            animal.coletarDrop();
            coletados++;
        }

        if (coletados == 0 && ferramentaFaltando != null) {
            throw new IllegalStateException("Você precisa de " + ferramentaFaltando + " para coletar esses drops!");
        }


        if (coletados > 0) {
            jogadorRepository.save(jogador);
        }
        return coletados;
    }
    /**
     * Verifica se falta alguma ferramenta obrigatória na fazenda para coletar
     * o drop do animal informado.
     *
     * @param animal  animal cujo requisito de ferramenta será avaliado
     * @param fazenda fazenda onde os itens disponíveis são verificados
     * @return {@code true} se o animal exigir balde ou tesoura e a fazenda não possuir o item correspondente;
     *         {@code false} caso contrário
     */
    private boolean faltaFerramenta(Animal animal, Fazenda fazenda) {
        TipoAnimal tipo = animal.getTipoAnimal();
        return (tipo.isExigeBalde() && !fazenda.isTemBalde())
                || (tipo.isExigeTesoura() && !fazenda.isTemTesoura());
    }
    /**
     * Retorna a descrição textual da ferramenta exigida pelo tipo de animal.
     *
     * @param tipo tipo de animal avaliado
     * @return {@code "um balde"} se o tipo exigir balde, ou {@code "uma tesoura"} caso contrário
     */
    private String nomeFerramenta(TipoAnimal tipo) {
        return tipo.isExigeBalde() ? "um balde" : "uma tesoura";
    }
    /**
     * Retorna o próximo nível de expansão disponível para a fazenda.
     *
     * @param nivelAtual nível atual da fazenda
     * @return próximo {@link NivelFazenda}, ou {@code null} se já estiver no nível máximo
     */
    public NivelFazenda getProximoNivel(NivelFazenda nivelAtual) {
        NivelFazenda[] niveis = NivelFazenda.values();
        int proximoIndice = nivelAtual.ordinal() + 1;

        if (proximoIndice >= niveis.length) {
            return null;
        }
        return niveis[proximoIndice];
    }
    /**
     * Aprimora o nível da fazenda do jogador, descontando o valor do upgrade
     * e persistindo a atualização.
     *
     * @param jogador jogador cuja fazenda será aprimorada
     * @throws IllegalStateException se a fazenda já estiver no nível máximo ou não houver saldo suficiente
     */
    @Transactional
    public void aprimorarFazenda(Jogador jogador) {
        Fazenda fazenda = jogador.getFazenda();
        NivelFazenda proximoNivel = getProximoNivel(fazenda.getNivel());

        if (proximoNivel == null) {
            throw new IllegalStateException("A fazenda ja esta no nivel maximo!");
        }

        int custo = proximoNivel.getValorUpgrade();

        if (jogador.getDinheiro() < custo) {
            throw new IllegalStateException(
                    "Dinheiro insuficiente! Necessario: " + custo + " | Atual: " + jogador.getDinheiro()
            );
        }

        jogador.descontarDinheiro(custo);
        fazenda.setNivel(proximoNivel);

        jogadorRepository.save(jogador);
    }
}