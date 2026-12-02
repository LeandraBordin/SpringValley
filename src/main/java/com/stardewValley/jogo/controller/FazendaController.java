package com.stardewValley.jogo.controller;

import com.stardewValley.jogo.business.command.ColherTudoCommand;
import com.stardewValley.jogo.business.command.Comando;
import com.stardewValley.jogo.business.command.PassarDiaCommand;
import com.stardewValley.jogo.business.facade.JogoFacade;
import com.stardewValley.jogo.infrastructure.entity.*;
import com.stardewValley.jogo.infrastructure.enums.CategoriaConstrucao;
import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import com.stardewValley.jogo.view.FazendaView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
/**
 * Controlador responsável pelas operações realizadas na Fazenda,
 * incluindo plantio de sementes, colheita, avanço de dia e acesso
 * às construções de animais (galinheiros e celeiros) para coleta de drops.
 */
@Component
public class FazendaController {
    private static final int MAX_DIAS_POR_VEZ = 112; // 1 ano (4 estacoes x 28 dias)
    @Autowired
    private JogoFacade jogoFacade;

    @Autowired
    private FazendaView fazendaView;
    /**
     * Abre o menu principal da fazenda e despacha as ações disponíveis
     * utilizando comandos mapeados por opção.
     *
     * @param jogadorInicial jogador atualmente em sessão
     */
    public void abrirMenu(Jogador jogadorInicial) {
        Long jogadorId = jogadorInicial.getId();
        int op;

        do {
            final Jogador jogador = jogoFacade.carregarJogador(jogadorId);
            final Fazenda fazenda = jogador.getFazenda();
            List<Construcao> galinheiros = fazenda.getConstrucoes().stream()
                    .filter(c -> c.getTipo().getCategoriaCompativel() == CategoriaConstrucao.GALINHEIRO)
                    .toList();

            List<Construcao> celeiros = fazenda.getConstrucoes().stream()
                    .filter(c -> c.getTipo().getCategoriaCompativel() == CategoriaConstrucao.CELEIRO)
                    .toList();

            int totalProdutos = fazenda.getEstoque().stream()
                    .mapToInt(ItemEstoque::getQuantidade)
                    .sum();

            op = fazendaView.exibirMenuFazenda(
                    fazenda,
                    totalProdutos,
                    !galinheiros.isEmpty(),
                    !celeiros.isEmpty()
            );

            Map<Integer, Comando> comandos = new HashMap<>();
            comandos.put(1, () -> fluxoPlantar(jogador));
            comandos.put(2, () -> executarColherTudo(jogador));
            comandos.put(3, () -> executarPassarDia(jogador, fazenda));
            comandos.put(0, () -> fazendaView.exibirMensagem("Voltando..."));
            comandos.put(6, () -> executarPassarVariosDias(jogador));
            if (!galinheiros.isEmpty()) {
                comandos.put(4, () -> menuConstrucao(galinheiros, jogador));
            }
            if (!celeiros.isEmpty()) {
                comandos.put(5, () -> menuConstrucao(celeiros, jogador));
            }

            comandos.getOrDefault(op, () -> fazendaView.exibirMensagem("Opcao invalida!")).executar();

        } while (op != 0);
    }
    /**
     * Permite ao jogador selecionar qual construção acessar quando houver mais de uma
     * da mesma categoria, redirecionando diretamente caso exista apenas uma.
     *
     * @param construcoes lista de construções da categoria selecionada
     * @param jogador     jogador atualmente em sessão
     */
    private void menuConstrucao(List<Construcao> construcoes, Jogador jogador) {
        if (construcoes.size() == 1) {
            menuAnimais(construcoes.getFirst(), jogador);
            return;
        }

        int op = fazendaView.escolherConstrucao(construcoes);
        if (op <= 0 || op > construcoes.size()) return;

        menuAnimais(construcoes.get(op - 1), jogador);
    }
    /**
     * Exibe o menu interno de uma construção específica para listar seus animais
     * e coletar os drops disponíveis.
     *
     * @param construcaoInicial construção selecionada
     * @param jogadorInicial    jogador atualmente em sessão
     */
    private void menuAnimais(Construcao construcaoInicial, Jogador jogadorInicial) {
        Long jogadorId = jogadorInicial.getId();
        Long construcaoId = construcaoInicial.getId();
        int op;
        do {
            final Jogador jogador = jogoFacade.carregarJogador(jogadorId);
            final Construcao construcao = jogador.getFazenda().getConstrucoes().stream()
                    .filter(c -> construcaoId != null && construcaoId.equals(c.getId()))
                    .findFirst()
                    .orElse(construcaoInicial);

            long dropsDisponiveis = construcao.getAnimais().stream()
                    .filter(Animal::isDropDisponivel)
                    .count();

            op = fazendaView.exibirMenuAnimais(construcao, dropsDisponiveis);

            switch (op) {
                case 1 -> fazendaView.listarAnimais(construcao.getAnimais());
                case 2 -> {
                    try {
                        int coletados = jogoFacade.coletarDrops(jogador, construcao);
                        if (coletados > 0) {
                            fazendaView.exibirMensagem(
                                    String.format("✔ %d drop(s) coletado(s) e enviado(s) para o estoque!", coletados)
                            );
                        } else {
                            fazendaView.exibirMensagem("Nenhum drop disponivel para coleta.");
                        }
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        fazendaView.exibirMensagem("Nao foi possivel coletar: " + e.getMessage());
                    }
                }
                case 0 -> fazendaView.exibirMensagem("Voltando...");
                default -> fazendaView.exibirMensagem("Opcao invalida!");
            }

        } while (op != 0);
    }
    /**
     * Conduz o fluxo de plantio de sementes disponíveis no estoque da fazenda.
     *
     * @param jogador jogador que realizará o plantio
     */
    private void fluxoPlantar(Jogador jogador) {
        Fazenda fazenda = jogador.getFazenda();
        Map<TipoPlanta, Integer> sementes = fazenda.getEstoqueSementes();

        List<TipoPlanta> tiposDisponiveis = sementes.entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getValue() > 0)
                .map(Map.Entry::getKey)
                .toList();

        if (tiposDisponiveis.isEmpty()) {
            fazendaView.exibirMensagem("Estoque de sementes vazio! Va ao Armazem comprar sementes.");
            return;
        }

        int opcao = fazendaView.escolherSemente(tiposDisponiveis, sementes);
        if (opcao <= 0 || opcao > tiposDisponiveis.size()) return;

        TipoPlanta tipoEscolhido = tiposDisponiveis.get(opcao - 1);

        int quantidade = fazendaView.pedirQuantidadePlantio();
        if (quantidade <= 0) return;

        try {
            int plantadas = jogoFacade.plantar(jogador, tipoEscolhido, quantidade);
            fazendaView.exibirMensagem(
                    String.format("✔ %d %s plantado(s) com sucesso!", plantadas, tipoEscolhido.getNome())
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            fazendaView.exibirMensagem("Nao foi possivel plantar: " + e.getMessage());
        }
    }
    /**
     * Executa o comando de colheita total das plantas prontas e exibe o resumo ao jogador.
     *
     * @param jogador jogador que realizará a colheita
     */
    private void executarColherTudo(Jogador jogador) {
        ColherTudoCommand command = new ColherTudoCommand(jogoFacade, jogador);
        command.executar();
        fazendaView.exibirResumoColheita(command.getUltimoResumo());
    }
    /**
     * Executa o comando de avanço de dia na fazenda e exibe o resumo do novo dia.
     *
     * @param jogador jogador em sessão
     * @param fazenda fazenda do jogador
     */
    private void executarPassarDia(Jogador jogador, Fazenda fazenda) {
        PassarDiaCommand command = new PassarDiaCommand(jogoFacade, jogador);
        command.executar();
        fazendaView.exibirResumoPassarDia(fazenda, command.getPlantasMortas());
    }
    /**
     * Pede ao jogador a quantidade de dias e executa a passagem de dia
     * repetidamente, acumulando as plantas mortas por mudança de estação.
     *
     * @param jogador jogador em sessão
     */
    private void executarPassarVariosDias(Jogador jogador) {
        int dias = fazendaView.pedirQuantidadeDias();
        if (dias <= 0) return;

        if (dias > MAX_DIAS_POR_VEZ) {
            fazendaView.exibirMensagem("Voce so pode passar ate " + MAX_DIAS_POR_VEZ + " dias de uma vez.");
            return;
        }

        Long jogadorId = jogador.getId();
        int totalMortas = 0;

        for (int i = 0; i < dias; i++) {
            Jogador atual = jogoFacade.carregarJogador(jogadorId);
            PassarDiaCommand command = new PassarDiaCommand(jogoFacade, atual);
            command.executar();
            totalMortas += command.getPlantasMortas();
        }

        Jogador atualizado = jogoFacade.carregarJogador(jogadorId);
        fazendaView.exibirResumoPassarVariosDias(atualizado.getFazenda(), dias, totalMortas);
    }
}