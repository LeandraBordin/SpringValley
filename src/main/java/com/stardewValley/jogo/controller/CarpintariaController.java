package com.stardewValley.jogo.controller;

import com.stardewValley.jogo.view.CarpintariaView;
import com.stardewValley.jogo.business.facade.JogoFacade;
import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.entity.Fazenda;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.enums.NivelFazenda;
import com.stardewValley.jogo.infrastructure.enums.TipoConstrucao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
/**
 * Controlador responsável pelas operações da Carpintaria,
 * permitindo ao jogador edificar novas construções, aprimorar estruturas existentes,
 * expandir o nível da fazenda e consultar as construções atuais.
 */
@Component
public class CarpintariaController {

    @Autowired
    private JogoFacade jogoFacade;

    @Autowired
    private CarpintariaView carpintariaView;
    /**
     * Abre o menu principal da carpintaria e direciona as opções escolhidas pelo jogador.
     *
     * @param jogadorInicial jogador atualmente em sessão
     */
    public void abrirMenu(Jogador jogadorInicial) {
        Long jogadorId = jogadorInicial.getId();
        carpintariaView.exibirBoasVindas();
        int op;

        do {
            Jogador jogador = jogoFacade.carregarJogador(jogadorId);
            carpintariaView.exibirOpcoes();
            op = carpintariaView.lerOpcao();

            switch (op) {
                case 1 -> fluxoConstruir(jogadorInicial);
                case 2 -> fluxoAprimorar(jogadorInicial);
                case 3 -> fluxoAprimorarFazenda(jogadorInicial);
                case 4 -> carpintariaView.exibirConstrucoesAtuais(jogadorInicial.getFazenda().getConstrucoes());
                case 0 -> carpintariaView.exibirMensagem("Saindo da carpintaria...");
            }
        } while (op != 0);
    }
    /**
     * Conduz o fluxo de escolha, confirmação e aquisição de uma nova construção.
     *
     * @param jogador jogador que realizará a construção
     */
    private void fluxoConstruir(Jogador jogador) {
        List<TipoConstrucao> catalogo = jogoFacade.getCatalogoConstrucoes();
        carpintariaView.exibirCatalogo(catalogo);
        carpintariaView.exibirMensagem("Digite 0 para cancelar.");

        int opcao = carpintariaView.lerOpcao();
        if (opcao == 0) return;
        if (opcao < 0 || opcao > catalogo.size()){
            carpintariaView.exibirMensagem("Opcao invalida!");
            return;
        }
        TipoConstrucao tipoEscolhido = catalogo.get(opcao - 1);
        carpintariaView.exibirResumoCompraConstrucao(tipoEscolhido, jogador.getDinheiro());

        if (!carpintariaView.lerConfirmacao()) {
            carpintariaView.exibirMensagem("Construcao cancelada.");
            return;
        }

        try {
            jogoFacade.construir(jogador, tipoEscolhido);
            carpintariaView.exibirSucessoConstrucao(tipoEscolhido, jogador.getDinheiro());
        } catch (IllegalArgumentException | IllegalStateException e) {
            carpintariaView.exibirMensagem("Erro ao construir: " + e.getMessage());
        }
    }
    /**
     * Conduz o fluxo de aprimoramento de uma construção já existente na fazenda.
     *
     * @param jogador jogador proprietário da construção
     */
    private void fluxoAprimorar(Jogador jogador) {
        List<Construcao> construcoes = jogador.getFazenda().getConstrucoes();

        if (construcoes.isEmpty()) {
            carpintariaView.exibirMensagem("Voce nao possui construcoes para aprimorar.");
            return;
        }

        carpintariaView.exibirConstrucoesParaAprimorar(construcoes);
        int opcao = carpintariaView.lerOpcao();
        if (opcao == 0) return;
        if (opcao < 0 || opcao > construcoes.size()) {
            carpintariaView.exibirMensagem("Opcao invalida!");
            return;
        }


        Construcao construcaoEscolhida = construcoes.get(opcao - 1);
        TipoConstrucao nivelAnterior = construcaoEscolhida.getTipo();
        TipoConstrucao proximoNivel = jogoFacade.getProximoNivelConstrucao(nivelAnterior);

        if (proximoNivel == null) {
            carpintariaView.exibirMensagem("Esta construcao ja esta no nivel maximo!");
            return;
        }

        carpintariaView.exibirResumoAprimoramento(nivelAnterior, proximoNivel, jogador.getDinheiro());

        if (!carpintariaView.lerConfirmacao()) {
            carpintariaView.exibirMensagem("Aprimoramento cancelado.");
            return;
        }

        try {
            jogoFacade.aprimorarConstrucao(jogador, construcaoEscolhida);
            carpintariaView.exibirSucessoAprimoramento(nivelAnterior, proximoNivel, jogador.getDinheiro());
        } catch (IllegalArgumentException | IllegalStateException e) {
            carpintariaView.exibirMensagem("Erro ao aprimorar: " + e.getMessage());
        }
    }
    /**
     * Conduz o fluxo de expansão do nível geral da fazenda, exibindo custo,
     * capacidade futura e solicitando confirmação antes de efetivar o upgrade.
     *
     * @param jogador jogador cuja fazenda será aprimorada
     */
    private void fluxoAprimorarFazenda(Jogador jogador) {
        Fazenda fazenda = jogador.getFazenda();
        NivelFazenda nivelAtual = fazenda.getNivel();
        NivelFazenda proximoNivel = jogoFacade.getProximoNivelFazenda(nivelAtual);

        if (proximoNivel == null) {
            carpintariaView.exibirMensagem("A fazenda ja esta no nivel maximo!");
            return;
        }

        int custo = proximoNivel.getValorUpgrade();

        carpintariaView.exibirMensagem(String.format("""
            \n=== APRIMORAR FAZENDA ===
            Nivel atual: %s (Capacidade: %d)
            Proximo nivel: %s (Nova capacidade: %d)
            Custo: %d | Seu saldo: %d
            1 - Confirmar aprimoramento
            0 - Cancelar aprimoramento
            """,
                nivelAtual.name(),
                nivelAtual.getCapacidade(),
                proximoNivel.name(),
                proximoNivel.getCapacidade(),
                custo,
                jogador.getDinheiro()));

        if (!carpintariaView.lerConfirmacao()) {
            carpintariaView.exibirMensagem("Aprimoramento cancelado.");
            return;
        }

        try {
            jogoFacade.aprimorarFazenda(jogador);
            carpintariaView.exibirMensagem(String.format(
                    "✔ Fazenda aprimorada para %s! Nova capacidade: %d (Saldo restante: %d)",
                    fazenda.getNivel().name(),
                    fazenda.getNivel().getCapacidade(),
                    jogador.getDinheiro()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            carpintariaView.exibirMensagem("Erro ao aprimorar fazenda: " + e.getMessage());
        }
    }

}