package com.stardewValley.jogo.view;


import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.enums.TipoConstrucao;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * View responsável pela interface de console da Carpintaria da Robin.
 * Exibe opções de construção, aprimoramento de estruturas, catálogo de construções
 * disponíveis e resumos de transações.
 */
@Component
public class CarpintariaView  extends ConsoleView {
    /**
     * Exibe o cabeçalho de boas-vindas da Carpintaria da Robin.
     */
    public void exibirBoasVindas() {
        System.out.println("""
                ╔══════════════════════════════════════════════╗
                ║            CARPINTARIA DA ROBIN              ║
                ╚══════════════════════════════════════════════╝
                """);
    }
    /**
     * Exibe o menu principal de ações disponíveis na carpintaria.
     */
    public void exibirOpcoes() {
        System.out.println("""
                1 - Construir
                2 - Aprimorar Construções
                3 - Aprimorar Fazenda
                4 - Ver construcoes atuais
                0 - Sair
                """);
    }
    /**
     * Exibe o catálogo de construções disponíveis para compra.
     *
     * @param catalogo Lista de tipos de construção disponíveis
     */
    public void exibirCatalogo(List<TipoConstrucao> catalogo) {
        String topo = "╔════╦══════════════════════╦════════════╦════════╗";
        String linha = "╠════╬══════════════════════╬════════════╬════════╣";
        String base  = "╚════╩══════════════════════╩════════════╩════════╝";

        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║              CONSTRUCOES DISPONIVEIS             ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println(topo);
        System.out.printf("║%s║%s║%s║%s║%n",
                centralizar("#", 4),
                centralizar("Nome", 22),
                centralizar("Capacidade", 12),
                centralizar("Preco", 8));
        System.out.println(linha);

        for (int i = 0; i < catalogo.size(); i++) {
            TipoConstrucao c = catalogo.get(i);
            System.out.printf("║%s║%s║%s║%s║%n",
                    centralizar(String.valueOf(i + 1), 4),
                    centralizar(c.getNome(), 22),
                    centralizar(String.valueOf(c.getCapacidade()), 12),
                    centralizar("G$" + c.getValor(), 8));
        }
        System.out.println(base);
    }
    /**
     * Exibe a lista de construções atualmente existentes na fazenda do jogador.
     * Caso não haja construções, exibe uma mensagem informativa.
     *
     * @param construcoes Lista de construções presentes na fazenda
     */
    public void exibirConstrucoesAtuais(List<Construcao> construcoes) {
        if (construcoes.isEmpty()) {
            System.out.println("Voce ainda nao tem construcoes na fazenda.");
            return;
        }

        String topo = "╔════╦══════════════════════╦════════════╦══════════╗";
        String linha = "╠════╬══════════════════════╬════════════╬══════════╣";
        String base = "╚════╩══════════════════════╩════════════╩══════════╝";

        System.out.println("╔════════════════════════════════════════════════════╗");
        System.out.println("║              SUAS CONSTRUCOES ATUAIS               ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println(topo);
        System.out.printf("║%s║%s║%s║%s║%n",
                centralizar("#", 4),
                centralizar("Nome", 22),
                centralizar("Capacidade", 12),
                centralizar("Animais", 10));
        System.out.println(linha);

        for (int i = 0; i < construcoes.size(); i++) {
            Construcao c = construcoes.get(i);
            System.out.printf("║%s║%s║%s║%s║%n",
                    centralizar(String.valueOf(i + 1), 4),
                    centralizar(c.getTipo().getNome(), 22),
                    centralizar(String.valueOf(c.getTipo().getCapacidade()), 12),
                    centralizar(c.getAnimais().size() + "/" + c.getTipo().getCapacidade(), 10));
        }
        System.out.println(base);
    }
    /**
     * Exibe as construções elegíveis para aprimoramento
     *
     * @param construcoes Lista de construções que podem ser aprimoradas
     */
    public void exibirConstrucoesParaAprimorar(List<Construcao> construcoes) {
        System.out.println("╔════════════════════════════════════════════════════╗");
        System.out.println("║         ESCOLHA UMA CONSTRUCAO PARA APRIMORAR     ║");
        System.out.println("╚════════════════════════════════════════════════════╝");

        for (int i = 0; i < construcoes.size(); i++) {
            Construcao c = construcoes.get(i);
            System.out.printf("%d - %s (Capacidade: %d | Animais: %d/%d)%n",
                    i + 1,
                    c.getTipo().getNome(),
                    c.getTipo().getCapacidade(),
                    c.getAnimais().size(),
                    c.getTipo().getCapacidade());
        }
        System.out.println("0 - Cancelar");
    }
    /**
     * Exibe o resumo financeiro e estrutural antes da confirmação de uma nova construção.
     *
     * @param tipo  Tipo de construção selecionada
     * @param saldo Saldo atual do jogador antes da compra
     */
    public void exibirResumoCompraConstrucao(TipoConstrucao tipo, int saldo) {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║     RESUMO DA CONSTRUCAO     ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.printf("  Construcao : %s%n", tipo.getNome());
        System.out.printf("  Capacidade : %d animais%n", tipo.getCapacidade());
        System.out.printf("  Preco      : G$%d%n", tipo.getValor());
        System.out.printf("  Saldo apos : G$%d%n", saldo - tipo.getValor());
        System.out.println("Confirmar? (1 - Sim / 0 - Nao)");
    }
    /**
     * Exibe o resumo comparativo antes da confirmação de um aprimoramento de construção.
     *
     * @param atual   Tipo atual da construção
     * @param proximo Próximo nível de construção a ser adquirido
     * @param saldo   Saldo atual do jogador antes do aprimoramento
     */
    public void exibirResumoAprimoramento(TipoConstrucao atual, TipoConstrucao proximo, int saldo) {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║    RESUMO DO APRIMORAMENTO   ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.printf("  Atual      : %s (cap. %d)%n", atual.getNome(), atual.getCapacidade());
        System.out.printf("  Proximo    : %s (cap. %d)%n", proximo.getNome(), proximo.getCapacidade());
        System.out.printf("  Preco      : G$%d%n", proximo.getValor());
        System.out.printf("  Saldo apos : G$%d%n", saldo - proximo.getValor());
        System.out.println("Confirmar? (1 - Sim / 0 - Nao)");
    }
    /**
     * Exibe a mensagem de sucesso após a conclusão de uma nova construção.
     *
     * @param tipo          Tipo de construção concluída
     * @param saldoRestante Saldo restante do jogador após o pagamento
     */
    public void exibirSucessoConstrucao(TipoConstrucao tipo, int saldoRestante) {
        System.out.printf("%n✔ %s construido com sucesso!%n  Saldo restante: G$%d%n%n",
                tipo.getNome(), saldoRestante);
    }
    /**
     * Exibe a mensagem de sucesso após o aprimoramento de uma construção.
     *
     * @param anterior      Tipo anterior da construção
     * @param proximo       Novo tipo da construção após o aprimoramento
     * @param saldoRestante Saldo restante do jogador após o pagamento
     */
    public void exibirSucessoAprimoramento(TipoConstrucao anterior, TipoConstrucao proximo, int saldoRestante) {
        System.out.printf("%n✔ %s aprimorado para %s com sucesso!%n  Saldo restante: G$%d%n%n",
                anterior.getNome(), proximo.getNome(), saldoRestante);
    }


}