package com.stardewValley.jogo.controller;

import com.stardewValley.jogo.infrastructure.enums.ItemRancho;
import com.stardewValley.jogo.view.RanchoView;
import com.stardewValley.jogo.business.facade.JogoFacade;
import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.enums.TipoAnimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
/**
 * Controlador responsável pelas interações do jogador no Rancho,
 * coordenando a compra de animais e sua alocação em construções compatíveis.
 */
@Component
public class RanchoController {

    @Autowired
    private JogoFacade jogoFacade;

    @Autowired
    private RanchoView ranchoView;
    /**
     * Abre o menu interativo do rancho e processa as escolhas do jogador.
     *
     * @param jogador jogador atualmente em sessão
     */
    public void abrirMenu(Jogador jogador) {
        int op;
        do {
            ranchoView.exibirBoasVindas();
            ranchoView.exibirOpcoes();
            op = ranchoView.lerOpcao();
            if (op == 0) return;
            if (op < 0 || op > 2){
                ranchoView.exibirMensagem("Opcao invalida!");
                return;
            }
            switch (op) {
                case 1 -> fluxoComprarAnimal(jogador);
                case 2 -> fluxoComprarItem(jogador);
                case 0 -> ranchoView.exibirMensagem("Saindo do rancho...");
                default -> ranchoView.exibirMensagem("Opcao invalida!");
            }
        } while (op != 0);
    }
    /**
     * Conduz o fluxo completo de compra de animais: verifica construções existentes,
     * filtra as compatíveis com o tipo escolhido, valida espaço disponível,
     * solicita quantidade e confirmação e delega a compra à fachada do jogo.
     *
     * @param jogador jogador que realizará a compra
     */
    private void fluxoComprarAnimal(Jogador jogador) {
        List<Construcao> construcoes = jogador.getFazenda().getConstrucoes();
        if (construcoes.isEmpty()) {
            ranchoView.exibirMensagem("Voce precisa construir um Galinheiro ou Celeiro na Carpintaria primeiro!");
            return;
        }

        List<TipoAnimal> catalogo = jogoFacade.getCatalogoAnimais();
        ranchoView.exibirCatalogoNumerado(catalogo, jogador.getDinheiro());

        int opcaoAnimal = ranchoView.lerOpcao();
        if (opcaoAnimal == 0) return;
        if (opcaoAnimal < 0 || opcaoAnimal > catalogo.size()){
            ranchoView.exibirMensagem("Opcao invalida!");
            return;
        }
        TipoAnimal animalEscolhido = catalogo.get(opcaoAnimal - 1);

        List<Construcao> compativeis = construcoes.stream()
                .filter(c -> c.getTipo().getCategoriaCompativel() == animalEscolhido.getConstrucaoCompativel())
                .toList();

        if (compativeis.isEmpty()) {
            ranchoView.exibirMensagem("Voce nao possui nenhuma construcao compativel com " + animalEscolhido.getNomeAnimal() + ".");
            return;
        }

        ranchoView.exibirConstrucoesCompativeis(compativeis);
        int opcaoConstrucao = ranchoView.lerOpcao();
        if (opcaoConstrucao == 0) return;
        if (opcaoConstrucao < 0 || opcaoConstrucao > compativeis.size()){
            ranchoView.exibirMensagem("Opcao invalida!");
            return;
        }
        Construcao construcaoEscolhida = compativeis.get(opcaoConstrucao - 1);
        int espacoDisponivel = construcaoEscolhida.getTipo().getCapacidade() - construcaoEscolhida.getAnimais().size();

        int quantidade = ranchoView.lerQuantidade(animalEscolhido, jogador.getDinheiro(), espacoDisponivel);
        if (quantidade <= 0) return;

        int total = animalEscolhido.getPrecoCompra() * quantidade;
        if (!ranchoView.confirmarCompra(animalEscolhido, quantidade, total, jogador.getDinheiro(), construcaoEscolhida)) {
            ranchoView.exibirMensagem("Compra cancelada.");
            return;
        }

        try {
            jogoFacade.comprarAnimal(jogador, animalEscolhido, quantidade, construcaoEscolhida);
            ranchoView.exibirSucessoCompra(animalEscolhido, quantidade, total, jogador.getDinheiro());
        } catch (IllegalArgumentException | IllegalStateException e) {
            ranchoView.exibirMensagem("Erro na compra: " + e.getMessage());
        }
    }

    /**
     * Conduz o fluxo de compra de itens do rancho (balde, tesoura e aquecedor).
     * O aquecedor exige a escolha da construção onde será instalado.
     *
     * @param jogador jogador que realizará a compra
     */
    private void fluxoComprarItem(Jogador jogador)  {
        ItemRancho[] itens = ItemRancho.values();
        ranchoView.exibirCatalogoItens(itens, jogador.getDinheiro());

        int opcaoItem = ranchoView.lerOpcao();
        if (opcaoItem == 0) return;
        if (opcaoItem < 0 || opcaoItem > itens.length) {
            ranchoView.exibirMensagem("Opcao invalida!");
            return;
        }
        ItemRancho itemEscolhido = itens[opcaoItem - 1];

        Construcao construcaoAlvo = null;
        if (itemEscolhido == ItemRancho.AQUECEDOR) {
            List<Construcao> construcoes = jogador.getFazenda().getConstrucoes();
            if (construcoes.isEmpty()) {
                ranchoView.exibirMensagem("Voce precisa construir um Galinheiro ou Celeiro na Carpintaria primeiro!");
                return;
            }

            ranchoView.exibirConstrucoesCompativeis(construcoes);
            int opcaoConstrucao = ranchoView.lerOpcao();
            if (opcaoConstrucao == 0) return;
            if (opcaoConstrucao < 0 || opcaoConstrucao > construcoes.size()) {
                ranchoView.exibirMensagem("Opcao invalida!");
                return;
            }
            construcaoAlvo = construcoes.get(opcaoConstrucao - 1);
        }

        try {
            jogoFacade.comprarItem(jogador, itemEscolhido, construcaoAlvo);
            ranchoView.exibirMensagem(String.format("✔ %s comprado! Saldo restante: G$%d",
                    itemEscolhido.getNome(), jogador.getDinheiro()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            ranchoView.exibirMensagem("Erro na compra: " + e.getMessage());
        }
    }
}