package com.stardewValley.jogo.view;

import com.stardewValley.jogo.business.FazendaService;
import com.stardewValley.jogo.infrastructure.entity.Animal;
import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.entity.Fazenda;
import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * View responsável pela interface de console da Fazenda.
 * Gerencia menus de plantio, colheita, passagem de dia e interação com
 * construções e animais.
 */
@Component
public class FazendaView extends ConsoleView {
    /**
     * Exibe o painel principal da fazenda com informações do dia, estação,
     * ocupação de plantio, estoque e opções de navegação.
     *
     * @param fazenda       Instância da fazenda atual
     * @param totalProdutos Quantidade total de produtos no estoque
     * @param temGalinheiro Indica se a fazenda possui galinheiro construído
     * @param temCeleiro    Indica se a fazenda possui celeiro construído
     * @return Opção numérica escolhida pelo jogador
     */
    public int exibirMenuFazenda(Fazenda fazenda, int totalProdutos, boolean temGalinheiro, boolean temCeleiro) {
        System.out.printf("""
                
                ╔══════════════════════════════════════════════╗
                ║  FAZENDA: %-35s║
                ║  Dia: %-2d | Estacao: %-25s║
                ║  Plantadas: %d/%d | Estoque: %d item(ns)       ║
                ╚══════════════════════════════════════════════╝
                1 - Plantar
                2 - Colher tudo
                3 - Passar dia (Dormir)
                """,
                fazenda.getNome(),
                fazenda.getDia(),
                fazenda.getEstacao().name().toLowerCase(),
                fazenda.getPlantasPlantadas().size(),
                fazenda.getNivel().getCapacidade(),
                totalProdutos);

        if (temGalinheiro) {
            System.out.println("4 - Ir para o Galinheiro");
        }
        if (temCeleiro) {
            System.out.println("5 - Ir para o Celeiro");
        }
        System.out.println("6 - Passar varios dias");
        System.out.println("0 - Voltar");

        return lerOpcao();
    }
    /**
     * Exibe uma lista numerada de construções para o jogador selecionar.
     *
     * @param construcoes Lista de construções disponíveis
     * @return Opção numérica escolhida pelo jogador (0 para voltar)
     */
    public int escolherConstrucao(List<Construcao> construcoes) {
        System.out.println("\n=== Escolha a construcao ===");
        for (int i = 0; i < construcoes.size(); i++) {
            Construcao c = construcoes.get(i);
            System.out.printf("%d - %s | Animais: %d/%d%n",
                    i + 1,
                    c.getTipo().getNome(),
                    c.getAnimais().size(),
                    c.getTipo().getCapacidade());
        }
        System.out.println("0 - Voltar");
        return lerOpcao();
    }
    /**
     * Exibe o menu de gerenciamento de animais dentro de uma construção específica.
     *
     * @param construcao       Construção selecionada
     * @param dropsDisponiveis Quantidade de drops prontos para coleta na construção
     * @return Opção numérica escolhida pelo jogador
     */
    public int exibirMenuAnimais(Construcao construcao, long dropsDisponiveis) {
        System.out.printf("""
                
                ╔══════════════════════════════════════════════╗
                ║  %-43s║
                ║  Animais: %d/%d | Drops prontos: %d             ║
                ╚══════════════════════════════════════════════╝
                1 - Ver animais
                2 - Coletar drops
                0 - Voltar
                """,
                construcao.getTipo().getNome(),
                construcao.getAnimais().size(),
                construcao.getTipo().getCapacidade(),
                dropsDisponiveis);

        return lerOpcao();
    }
    /**
     * Lista todos os animais alojados em uma construção, exibindo fase de crescimento
     * e status de produção de drops.
     *
     * @param animais Lista de animais presentes na construção
     */
    public void listarAnimais(List<Animal> animais) {
        if (animais.isEmpty()) {
            System.out.println("Nenhum animal nesta construcao ainda.");
            return;
        }

        System.out.println("\n=== ANIMAIS ===");
        for (int i = 0; i < animais.size(); i++) {
            Animal a = animais.get(i);
            String fase = a.isAdulto() ? "Adulto" : "Bebê";
            String statusDrop = !a.isAdulto()
                    ? "Não produz"
                    : (a.isDropDisponivel() ? "Drop pronto!" : "Produzindo...");

            System.out.printf("%d - %s [%s] (%s)%n",
                    i + 1,
                    a.getTipoAnimal().getNomeAnimal(),
                    fase,
                    statusDrop);
        }
    }
    /**
     * Exibe as sementes disponíveis no estoque e lê a escolha do jogador para plantio.
     *
     * @param tiposDisponiveis Lista ordenada dos tipos de semente disponíveis
     * @param sementes         Mapa associando cada tipo de planta à quantidade em estoque
     * @return Opção numérica escolhida pelo jogador (0 para cancelar)
     */
    public int escolherSemente(List<TipoPlanta> tiposDisponiveis, Map<TipoPlanta, Integer> sementes) {
        System.out.println("\n=== SEMENTES NO ESTOQUE ===");
        for (int i = 0; i < tiposDisponiveis.size(); i++) {
            TipoPlanta tipo = tiposDisponiveis.get(i);
            int qtd = sementes.getOrDefault(tipo, 0);
            System.out.printf("%d - %s (x%d) | %d dias para crescer%n",
                    i + 1, tipo.getNome(), qtd, tipo.getDiasCrescimento());
        }
        System.out.println("0 - Cancelar");

        System.out.print("Escolha a semente: ");
        return lerOpcao();
    }
    /**
     * Solicita ao jogador a quantidade de sementes que deseja plantar.
     *
     * @return Quantidade numérica informada pelo jogador
     */
    public int pedirQuantidadePlantio() {
        System.out.print("Quantas deseja plantar? ");
        return lerOpcao();
    }
    /**
     * Exibe o resumo da colheita realizada, informando a quantidade colhida
     * e o valor total estimado, ou uma mensagem caso não haja plantas prontas.
     *
     * @param resumo Objeto contendo os dados da colheita realizada
     */
    public void exibirResumoColheita(FazendaService.ResumoColheita resumo) {
        if (resumo != null && resumo.getQuantidadeColhida() > 0) {
            System.out.printf("✔ %d planta(s) colhida(s)! Valor total estimado: $%d%n",
                    resumo.getQuantidadeColhida(), resumo.getValorEstimadoTotal());
        } else {
            System.out.println("Nenhuma planta pronta para colheita no momento.");
        }
    }
    /**
     * Exibe o resumo da passagem de dia, informando o novo dia, a estação atual
     * e eventuais plantas perdidas por mudança de estação.
     *
     * @param fazenda Instância atualizada da fazenda
     * @param mortas  Quantidade de plantas que morreram na virada de estação
     */
    public void exibirResumoPassarDia(Fazenda fazenda, int mortas) {
        System.out.printf("☀ Novo dia! Dia %d (%s).%n",
                fazenda.getDia(), fazenda.getEstacao().name().toLowerCase());
        if (mortas > 0) {
            System.out.printf("⚠ %d planta(s) morreram na mudança de estação.%n", mortas);
        }
    }

    /**
     * Solicita ao jogador quantos dias deseja passar de uma vez.
     *
     * @return quantidade de dias informada (0 ou negativo para cancelar)
     */
    public int pedirQuantidadeDias() {
        System.out.print("Quantos dias deseja passar? (0 para cancelar): ");
        return lerOpcao();
    }
    /**
     * Exibe o resumo após passar vários dias seguidos.
     *
     * @param fazenda Fazenda já atualizada
     * @param dias    Quantidade de dias passados
     * @param mortas  Total de plantas que morreram durante o período
     */
    public void exibirResumoPassarVariosDias(Fazenda fazenda, int dias, int mortas) {
        System.out.printf("☀ %d dia(s) se passaram! Agora e dia %d (%s).%n",
                dias, fazenda.getDia(), fazenda.getEstacao().name().toLowerCase());
        if (mortas > 0) {
            System.out.printf("⚠ %d planta(s) morreram nas mudancas de estacao.%n", mortas);
        }
    }
}