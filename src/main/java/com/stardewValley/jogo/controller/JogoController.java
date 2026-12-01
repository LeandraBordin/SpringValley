package com.stardewValley.jogo.controller;

import com.stardewValley.jogo.business.facade.JogoFacade;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.InputMismatchException;
import java.util.Scanner;
/**
 * Controlador principal do jogo responsável por iniciar a sessão do jogador
 * e gerenciar o loop de navegação entre os principais locais:
 * Fazenda, Armazém, Rancho e Carpintaria.
 */
@Component
public class JogoController {

    @Autowired
    private MenuPrincipalController menu;
    @Autowired
    private ArmazemController armazemController;
    @Autowired
    private FazendaController fazendaController;
    @Autowired
    private CarpintariaController carpintariaController;
    @Autowired
    private RanchoController ranchoController;

    private final Scanner scanner = new Scanner(System.in);
    @Autowired
    private JogoFacade jogoFacade;

    /**
     * Inicia o fluxo do jogo exibindo o menu de seleção/criação de save.
     * Caso um jogador seja carregado, prossegue para o menu principal da partida.
     */
    public void iniciar() {
        Jogador jogador = menu.menuJogador();

        if (jogador == null) {
            System.out.println("Encerrando o jogo...");
            return;
        }

        menuPrincipal(jogador);
    }
        /**
     * Exibe o painel de status do jogador e controla a navegação entre
     * os módulos do jogo até que o jogador opte por sair.
     *
     * @param jogadorInicial jogador ativo na partida
     */
    private void menuPrincipal(Jogador jogadorInicial) {
        Long jogadorId = jogadorInicial.getId();
        System.out.printf("Bem-vindo ao jogo, %s!%n", jogadorInicial.getNome());
        int opcao = -1;
        do {
            Jogador jogador = jogoFacade.carregarJogador(jogadorId);
            try {
            System.out.printf("""
                            \n========================================
                            Fazenda: %s | Dia: %d | Estação: %s
                            Saldo: G$%d
                            ========================================
                            1 - Ir para a Fazenda
                            2 - Ir para o Armazém
                            3 - Ir para o Rancho
                            4 - Ir para a Carpintaria
                            0 - Sair
                            """,
                    jogadorInicial.getFazenda().getNome(),
                    jogadorInicial.getFazenda().getDia(),
                    jogadorInicial.getFazenda().getEstacao().name().toLowerCase(),
                    jogadorInicial.getDinheiro());

            try {
                opcao = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Opção inválida!");
                scanner.nextLine();
                continue;
            }
        } catch (RuntimeException e) {
                System.out.println("Ocorreu um erro inesperado: " + e.getMessage());
                System.out.println("Voltando ao menu principal...");
                opcao = -1;
            }
            switch (opcao) {
                case 1 -> fazendaController.abrirMenu(jogador);
                case 2 -> armazemController.abrirMenu(jogador);
                case 3 -> ranchoController.abrirMenu(jogador);
                case 4 -> carpintariaController.abrirMenu(jogador);
                case 0 -> System.out.println("Até logo!");
                default -> System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }
}