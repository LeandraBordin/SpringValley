package com.stardewValley.jogo.business.facade;

import com.stardewValley.jogo.business.*;
import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.entity.ItemEstoque;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.enums.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
/**
 * Fachada responsável por centralizar e orquestrar o acesso às regras de negócio
 * do jogo, delegando operações de ciclo diário, fazenda, armazém, carpintaria e rancho
 * para os serviços correspondentes.
 */
@Component
public class JogoFacade {

    @Autowired
    private JogadorService jogadorService;
    @Autowired
    private FazendaService fazendaService;
    @Autowired
    private ArmazemService armazemService;
    @Autowired
    private CarpintariaService carpintariaService;
    @Autowired
    private RanchoService ranchoService;

    // --- CICLO DIÁRIO ---
    /**
     * Avança o jogo em um dia, atualizando o estado da fazenda e salvando o progresso do jogador.
     *
     * @param jogador jogador ativo
     * @return quantidade de plantas que morreram na virada do dia
     */
    @Transactional
    public int passarDia(Jogador jogador) {
        int plantasMortas = jogador.getFazenda().passarDia();
        // Quando migrar o RanchoService, basta adicionar a rotina diária dos animais aqui
        jogadorService.salvarProgresso(jogador);
        return plantasMortas;
    }
    // --- FAZENDA ---
    /**
     * Planta sementes na fazenda do jogador.
     *
     * @param jogador    jogador que realiza o plantio
     * @param tipoPlanta tipo da planta a ser cultivada
     * @param quantidade quantidade desejada
     * @return quantidade efetivamente plantada
     */
    @Transactional
    public int plantar(Jogador jogador, TipoPlanta tipoPlanta, int quantidade) {
        return fazendaService.plantar(jogador, tipoPlanta, quantidade);
    }
    /**
     * Realiza a colheita em massa de todas as plantas prontas na fazenda.
     *
     * @param jogador jogador que realiza a colheita
     * @return {@link FazendaService.ResumoColheita} com o total colhido e valor estimado
     */
    @Transactional
    public FazendaService.ResumoColheita colherTudo(Jogador jogador) {
        return fazendaService.colherEmMassa(jogador);
    }
    /**
     * Coleta todos os drops disponíveis dos animais de uma construção específica.
     *
     * @param jogador    jogador proprietário da fazenda
     * @param construcao construção cujos drops serão coletados
     * @return quantidade de drops coletados
     */
    @Transactional
    public int coletarDrops(Jogador jogador, Construcao construcao) {
        return fazendaService.coletarDrops(jogador, construcao);
    }
    // --- ARMAZÉM ---
    /**
     * Retorna o catálogo completo de sementes disponíveis no armazém.
     *
     * @return lista de {@link TipoPlanta}
     */
    public List<TipoPlanta> getCatalogoSementes() {
        return armazemService.getCatalogo();
    }
    /**
     * Retorna o catálogo de sementes filtradas por estação.
     *
     * @param estacao estação desejada
     * @return lista de {@link TipoPlanta} compatíveis com a estação
     */
    public List<TipoPlanta> getCatalogoSementesPorEstacao(Estacoes estacao) {
        return armazemService.getCatalogoPorEstacao(estacao);
    }
    /**
     * Efetua a compra de sementes no armazém.
     *
     * @param jogador    jogador comprador
     * @param planta     tipo de semente
     * @param quantidade quantidade a comprar
     */
    @Transactional
    public void comprar(Jogador jogador, TipoPlanta planta, int quantidade) {
        armazemService.comprar(jogador, planta, quantidade);
    }
    /**
     * Efetua a venda de itens do estoque da fazenda no armazém.
     *
     * @param jogador    jogador vendedor
     * @param item       item do estoque a ser vendido
     * @param quantidade quantidade a vender
     */
    @Transactional
    public void vender(Jogador jogador, ItemEstoque item, int quantidade) {
        armazemService.vender(jogador, item, quantidade);
    }
    // --- CARPINTARIA ---
    /**
     * Retorna o catálogo completo de construções disponíveis na carpintaria.
     *
     * @return lista de {@link TipoConstrucao}
     */
    public List<TipoConstrucao> getCatalogoConstrucoes() {
        return carpintariaService.getCatalogo();
    }
    /**
     * Constrói uma nova construção na fazenda do jogador.
     *
     * @param jogador jogador solicitante
     * @param tipo    tipo da construção
     */
    @Transactional
    public void construir(Jogador jogador, TipoConstrucao tipo) {
        carpintariaService.construir(jogador, tipo);
    }
    /**
     * Aprimora uma construção existente para o próximo nível.
     *
     * @param jogador    jogador proprietário
     * @param construcao construção a ser aprimorada
     */
    @Transactional
    public void aprimorarConstrucao(Jogador jogador, Construcao construcao) {
        carpintariaService.aprimorar(jogador, construcao);
    }
    /**
     * Retorna o próximo nível de aprimoramento de uma construção.
     *
     * @param tipoAtual tipo atual da construção
     * @return próximo {@link TipoConstrucao}, ou {@code null} se estiver no nível máximo
     */
    public TipoConstrucao getProximoNivelConstrucao(TipoConstrucao tipoAtual) {
        return carpintariaService.getProximoNivel(tipoAtual);
    }
    /**
     * Aprimora o nível de expansão da fazenda do jogador.
     *
     * @param jogador jogador cuja fazenda será aprimorada
     */
    public void aprimorarFazenda(Jogador jogador) {
        fazendaService.aprimorarFazenda(jogador);
    }
    /**
     * Retorna o próximo nível de expansão disponível para a fazenda.
     *
     * @param nivelAtual nível atual da fazenda
     * @return próximo {@link NivelFazenda}, ou {@code null} se estiver no nível máximo
     */
    public NivelFazenda getProximoNivelFazenda(NivelFazenda nivelAtual) {
        return fazendaService.getProximoNivel(nivelAtual);
    }
    // --- RANCHO ---
    /**
     * Retorna o catálogo completo de animais disponíveis no rancho.
     *
     * @return lista de {@link TipoAnimal}
     */
    public List<TipoAnimal> getCatalogoAnimais() {
        return ranchoService.getCatalogo();
    }
    /**
     * Efetua a compra de animais no rancho e os aloca na construção informada.
     *
     * @param jogador    jogador comprador
     * @param tipoAnimal tipo do animal
     * @param quantidade quantidade de animais
     * @param construcao construção de destino
     */
    @Transactional
    public void comprarAnimal(Jogador jogador, TipoAnimal tipoAnimal, int quantidade, Construcao construcao) {
        ranchoService.comprarAnimal(jogador, tipoAnimal, quantidade, construcao);
    }
    /**
     * Delega ao serviço de rancho a compra de um item e a aplicação do seu efeito
     * na fazenda ou na construção selecionada.
     *
     * @param jogador    jogador que realiza a compra
     * @param item       item de rancho a ser adquirido
     * @param construcao construção de destino, quando aplicável ao item escolhido
     */
    public void comprarItem(Jogador jogador, ItemRancho item,Construcao construcao){
        ranchoService.comprarItem(jogador,item,construcao);
    }
    // --- JOGADOR ---
    /**
     * Carrega um jogador a partir do seu identificador para recuperação de estado e progresso.
     *
     * @param jogadorId identificador único do jogador
     * @return instância de {@link Jogador} correspondente ao identificador informado
     */
    public Jogador carregarJogador(Long jogadorId) {
        return jogadorService.carregarJogador(jogadorId);
    }
}