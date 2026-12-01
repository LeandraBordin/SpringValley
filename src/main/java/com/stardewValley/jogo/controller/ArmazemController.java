package com.stardewValley.jogo.controller;


import com.stardewValley.jogo.view.ArmazemView;
import com.stardewValley.jogo.business.facade.JogoFacade;
import com.stardewValley.jogo.infrastructure.entity.ItemEstoque;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.enums.Estacoes;
import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
/**
 * Controlador responsável pelas interações do jogador no Armazém,
 * coordenando a compra de sementes (catálogo completo ou filtrado por estação)
 * e a venda de itens armazenados no estoque da fazenda.
 */
@Component
public class ArmazemController {
    @Autowired
    private JogoFacade jogoFacade;
    @Autowired
    private ArmazemView armazemView;
    /**
     * Abre o menu interativo do armazém e processa as opções escolhidas pelo jogador
     * até que a saída seja selecionada.
     *
     * @param jogadorInicial jogador atualmente em sessão
     */
    public void abrirMenu(Jogador jogadorInicial) {
        Long jogadorId = jogadorInicial.getId();
        armazemView.exibirMensagemBoasVindas(jogadorInicial);

        int op = -1;
        do {
            Jogador jogador = jogoFacade.carregarJogador(jogadorId);
            armazemView.exibirOpcoesLoja();
            op = armazemView.lerOpcaoPlanta(3);

            switch (op) {
                case 1 -> realizarCompra(jogadorInicial, jogoFacade.getCatalogoSementes());
                case 2 -> {
                    Estacoes estacao = armazemView.lerEstacao();
                    if (estacao != null) {
                        List<TipoPlanta> catalogoEstacao = jogoFacade.getCatalogoSementesPorEstacao(estacao);
                        if (catalogoEstacao.isEmpty()) {
                            armazemView.exibirMensagem("Nenhuma planta disponível para esta estação.");
                        } else {
                            realizarCompra(jogadorInicial, catalogoEstacao);
                        }
                    }
                }
                case 3 -> realizarVenda(jogadorInicial);
                case 0 -> armazemView.exibirMensagem("Saindo do armazém...");
            }
        } while (op != 0);
    }
    /**
     * Conduz o fluxo de compra de sementes a partir de um catálogo informado,
     * solicitando seleção, quantidade e confirmação antes de delegar à fachada do jogo.
     *
     * @param jogador  jogador que realizará a compra
     * @param catalogo lista de tipos de plantas disponíveis para compra
     */
    public void realizarCompra(Jogador jogador, List<TipoPlanta> catalogo) {
        armazemView.exibirLojaNumerada(catalogo, jogador.getDinheiro());

        int opcao = armazemView.lerOpcaoPlanta(catalogo.size());
        if (opcao == 0) return;

        TipoPlanta plantaEscolhida = catalogo.get(opcao - 1);
        int quantidade = armazemView.lerQuantidade(plantaEscolhida, jogador.getDinheiro());
        if (quantidade <= 0) return;

        int total = plantaEscolhida.getPrecoCompra() * quantidade;
        if (!armazemView.confirmarCompra(plantaEscolhida, quantidade, total, jogador.getDinheiro())) {
            armazemView.exibirMensagem("Compra cancelada.");
            return;
        }

        try {
            jogoFacade.comprar(jogador, plantaEscolhida, quantidade);
            armazemView.exibirSucessoCompra(plantaEscolhida, quantidade, total, jogador.getDinheiro());
        } catch (IllegalArgumentException | IllegalStateException e) {
            armazemView.exibirMensagem("Erro na compra: " + e.getMessage());
        }
    }
    /**
     * Conduz o fluxo de venda de itens presentes no estoque da fazenda do jogador,
     * validando disponibilidade, quantidade e confirmação antes de concluir a transação.
     *
     * @param jogador jogador que realizará a venda
     */
    public void realizarVenda(Jogador jogador) {
        List<ItemEstoque> estoque = jogador.getFazenda().getEstoque();

        if (estoque.isEmpty()) {
            armazemView.exibirMensagem("Seu estoque está vazio! Colha algo ou colete drops antes de vender.");
            return;
        }

        armazemView.exibirEstoqueParaVenda(estoque, jogador.getDinheiro());

        int opcao = armazemView.lerOpcaoPlanta(estoque.size());
        if (opcao == 0) return;

        ItemEstoque itemEscolhido = estoque.get(opcao - 1);
        int quantidade = armazemView.lerQuantidadeVenda(itemEscolhido);
        if (quantidade <= 0) return;

        int totalRecebido = itemEscolhido.getValorVenda() * quantidade;
        if (!armazemView.confirmarVenda(itemEscolhido, quantidade, totalRecebido, jogador.getDinheiro())) {
            armazemView.exibirMensagem("Venda cancelada.");
            return;
        }

        try {
            jogoFacade.vender(jogador, itemEscolhido, quantidade);
            armazemView.exibirSucessoVenda(itemEscolhido, quantidade, totalRecebido, jogador.getDinheiro());
        } catch (IllegalArgumentException | IllegalStateException e) {
            armazemView.exibirMensagem("Erro na venda: " + e.getMessage());
        }
    }
}
