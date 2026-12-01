package com.stardewValley.jogo.controller;

import com.stardewValley.jogo.business.JogadorService;
import com.stardewValley.jogo.business.dto.CriarJogadorDTO;
import com.stardewValley.jogo.business.dto.JogadorResumoDTO;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
/**
 * Controlador responsável pelo menu inicial de gerenciamento de saves,
 * permitindo criar novos jogadores, carregar partidas existentes e excluir saves.
 */
@Component
public class MenuPrincipalController {

    @Autowired
    private JogadorService jogadorService;

    private final Scanner scanner = new Scanner(System.in);
    /**
     * Solicita os dados do novo jogador e da fazenda, valida o limite de saves
     * e cria um novo registro por meio do {@link JogadorService}.
     */
    public void criarJogador() {
        try {
            jogadorService.verificarLimiteJogadores();

            System.out.println("Digite o nome do jogador:");
            String nome = scanner.next();
            System.out.println("Digite o nome da fazenda:");
            String nomeFazenda = scanner.next();

            CriarJogadorDTO dto = new CriarJogadorDTO(nome, nomeFazenda);
            JogadorResumoDTO criado = jogadorService.criarJogador(dto);

            System.out.println("Jogador " + criado.getNome() + " criado com sucesso!");
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Captura tanto "Limite de jogadores atingido!" quanto erros de nome vazio
            System.out.println(e.getMessage());
        }
    }
    /**
     * Lista os saves disponíveis e carrega o jogador escolhido pelo usuário.
     * Caso não existam saves, solicita a criação de um novo jogador antes de prosseguir.
     *
     * @return instância completa de {@link Jogador} carregada, ou {@code null} se cancelado/inválido
     */
    public Jogador selecionarJogador() {
        List<JogadorResumoDTO> saves = jogadorService.listarSaves();

        while (saves.isEmpty()) {
            System.out.println("Nenhum save encontrado. Crie um jogador para continuar:");
            criarJogador();
            saves = jogadorService.listarSaves();
        }

        System.out.println("\n=== SELECIONE SEU SAVE ===");
        for (int i = 0; i < saves.size(); i++) {
            JogadorResumoDTO save = saves.get(i);
            System.out.printf("%d - %s | Fazenda: %s | Dinheiro: %dG%n",
                    (i + 1), save.getNome(), save.getNomeFazenda(), save.getDinheiro());
        }
        System.out.println("0 - Voltar");

        int opcao;
        try {
            opcao = scanner.nextInt();
        } catch (InputMismatchException e) {
            System.out.println("Opção inválida! Digite apenas números.");
            scanner.nextLine();
            return null;
        }

        if (opcao <= 0 || opcao > saves.size()) {
            return null;
        }

        Long idEscolhido = saves.get(opcao - 1).getId();

        try {
            Jogador jogadorAtivo = jogadorService.carregarJogador(idEscolhido);
            System.out.println("Bem-vindo de volta, " + jogadorAtivo.getNome() + "!");
            return jogadorAtivo;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }
    /**
     * Lista os saves disponíveis e remove o registro selecionado pelo usuário.
     */
    public void excluirJogador() {
        List<JogadorResumoDTO> saves = jogadorService.listarSaves();

        if (saves.isEmpty()) {
            System.out.println("Nenhum save encontrado para excluir.");
            return;
        }

        System.out.println("\n=== SELECIONE O SAVE PARA EXCLUIR ===");
        for (int i = 0; i < saves.size(); i++) {
            JogadorResumoDTO save = saves.get(i);
            System.out.printf("%d - %s | Fazenda: %s | Dinheiro: %dG%n",
                    (i + 1), save.getNome(), save.getNomeFazenda(), save.getDinheiro());
        }
        System.out.println("0 - Cancelar");

        try {
            int opcao = scanner.nextInt();
            if (opcao <= 0 || opcao > saves.size()) {
                System.out.println("Exclusão cancelada.");
                return;
            }

            JogadorResumoDTO selecionado = saves.get(opcao - 1);
            jogadorService.deletarSave(selecionado.getId());
            System.out.println("Save de " + selecionado.getNome() + " excluído com sucesso!");
        } catch (InputMismatchException e) {
            System.out.println("Opção inválida!");
            scanner.nextLine();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    /**
     * Exibe o menu inicial de gerenciamento de jogos e retorna o jogador selecionado
     * quando o usuário inicia uma partida.
     *
     * @return {@link Jogador} escolhido para jogar, ou {@code null} se o usuário optar por sair
     */
    public Jogador menuJogador() {
        int op = 0;
        do {
            System.out.println("""
                1 - Selecionar jogo
                2 - Criar novo jogo
                3 - Excluir jogo
                0 - Sair
                """);
            try {
                op = scanner.nextInt();
                switch (op) {
                    case 1 -> {
                        Jogador jogador = selecionarJogador();
                        if (jogador != null) {
                            return jogador;
                        }
                    }
                    case 2 -> criarJogador();
                    case 3 -> excluirJogador();
                    case 0 -> System.out.println("Saindo do jogo...");
                    default -> System.out.println("Opção inválida!");
                }
            }catch (InputMismatchException e) {
                System.out.println("Opção inválida!");
                scanner.nextLine();
                op = -1;
            }
        } while (op != 0);

        return null;
    }
}
