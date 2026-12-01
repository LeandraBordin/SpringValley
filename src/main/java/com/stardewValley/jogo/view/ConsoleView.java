package com.stardewValley.jogo.view;

import java.util.InputMismatchException;
import java.util.Scanner;


/**
 * Classe base abstrata para as views de interface via console do jogo.
 * Fornece utilitários comuns para formatação de texto, leitura de entradas,
 * confirmações e exibição de mensagens.
 */
public abstract class ConsoleView {

    protected static final Scanner scanner = new Scanner(System.in);
    /**
     * Centraliza um texto dentro de uma largura específica preenchendo com espaços.
     *
     * @param texto   Texto a ser centralizado
     * @param largura Largura total desejada
     * @return Texto centralizado
     */
    protected String centralizar(String texto, int largura) {
        if (texto == null) {
            return "";
        }
        if (texto.length() >= largura) {
            return texto;
        }
        int espacosTotais = largura - texto.length();
        int esquerda = espacosTotais / 2;
        int direita = espacosTotais - esquerda;
        return " ".repeat(esquerda) + texto + " ".repeat(direita);
    }
    /**
     * Lê uma opção digitada pelo usuário no console.
     * Caso a entrada não seja um número válido, exibe uma mensagem de erro
     * e retorna {@code -1}.
     *
     * @return Valor digitado ou {@code -1} em caso de entrada inválida
     */
    public int lerOpcao() {
        try {
            int valor = scanner.nextInt();
            scanner.nextLine(); // limpa quebra de linha pendente
            return valor;
        } catch (InputMismatchException e) {
            System.out.println("Digite apenas numeros!");
            scanner.nextLine(); // limpa entrada inválida
            return -1;
        }
    }
    /**
     * Solicita e valida uma confirmação do usuário (1 para Sim, 0 para Não).
     * Repete a leitura até que uma opção válida seja informada.
     *
     * @return {@code true} se o usuário digitar 1 (Sim), {@code false} se digitar 0 (Não)
     */
    public boolean lerConfirmacao() {
        while (true) {
            int resposta = lerOpcao();
            if (resposta == 1) {
                return true;
            }
            if (resposta == 0) {
                return false;
            }
            System.out.println("Opcao invalida! Digite 1 para Sim ou 0 para Nao.");
        }
    }
    /**
     * Exibe uma mensagem simples no console.
     *
     * @param mensagem Texto a ser exibido
     */
    public void exibirMensagem(String mensagem) {
        System.out.println(mensagem);
    }
}