package com.stardewValley.jogo.business;

import com.stardewValley.jogo.business.util.CalculadoraComercial;
import com.stardewValley.jogo.infrastructure.entity.Animal;
import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.entity.Fazenda;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.enums.ItemRancho;
import com.stardewValley.jogo.infrastructure.enums.TipoAnimal;
import com.stardewValley.jogo.infrastructure.repository.JogadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
/**
 * Serviço responsável pelas regras de negócio do Rancho,
 * fornecendo o catálogo de animais e processando sua compra e alocação em construções.
 */
@Service
public class RanchoService {

    @Autowired
    private JogadorRepository jogadorRepository;
    /**
     * Retorna o catálogo completo de animais disponíveis para compra.
     *
     * @return lista com todos os valores de {@link TipoAnimal}
     */
    public List<TipoAnimal> getCatalogo() {
        return Arrays.asList(TipoAnimal.values());
    }
    /**
     * Efetua a compra de um ou mais animais, validando compatibilidade com a construção,
     * capacidade disponível e saldo do jogador antes de adicioná-los e salvar o progresso.
     *
     * @param jogador    jogador comprador
     * @param tipoAnimal tipo de animal a ser adquirido
     * @param quantidade quantidade de animais
     * @param construcao construção de destino onde os animais serão alojados
     * @throws IllegalArgumentException se algum parâmetro obrigatório for inválido
     * @throws IllegalStateException    se a construção for incompatível, não tiver espaço ou faltar saldo
     */
    @Transactional
    public void comprarAnimal(Jogador jogador, TipoAnimal tipoAnimal, int quantidade, Construcao construcao) {
        if (jogador == null || tipoAnimal == null || construcao == null || quantidade <= 0) {
            throw new IllegalArgumentException("Dados inválidos para compra de animal.");
        }

        if (tipoAnimal.getConstrucaoCompativel() != construcao.getTipo().getCategoriaCompativel()) {
            throw new IllegalStateException("Construção incompatível para " + tipoAnimal.getNome() + ".");
        }

        if (construcao.getAnimais().size() + quantidade > construcao.getTipo().getCapacidade()) {
            throw new IllegalStateException(construcao.getTipo().getNome() + " não possui espaço suficiente!");
        }

        int totalApagar = CalculadoraComercial.calcularTotalCompra(tipoAnimal,quantidade);
        jogador.descontarDinheiro(totalApagar);

        for (int i = 0; i < quantidade; i++) {
            construcao.adicionarAnimal(new Animal(tipoAnimal));
        }

        jogadorRepository.save(jogador);
    }
    /**
     * Realiza a compra de um item de rancho para o jogador e aplica seu efeito
     * na fazenda ou na construção selecionada dentro de uma transação.
     *
     * <p>Itens como {@code BALDE} e {@code TESOURA} são ativados na fazenda do
     * jogador (permitindo apenas uma unidade de cada), enquanto {@code AQUECEDOR}
     * exige uma construção válida e é instalado nela caso ainda não exista.</p>
     *
     * @param jogador    jogador que está efetuando a compra
     * @param item       tipo de item de rancho a ser adquirido
     * @param construcao construção de destino, obrigatória quando {@code item} for {@code ItemRancho.AQUECEDOR}
     * @throws IllegalArgumentException se {@code jogador} ou {@code item} forem nulos,
     *                                  ou se {@code construcao} for nula ao comprar um aquecedor
     * @throws IllegalStateException    se o jogador já possuir o item na fazenda,
     *                                  se a construção já tiver aquecedor instalado ou
     *                                  se o saldo do jogador for insuficiente
     */
    @Transactional
    public void comprarItem(Jogador jogador, ItemRancho item, Construcao construcao) {
        if (jogador == null || item == null) {
            throw new IllegalArgumentException("Dados inválidos para compra de item.");
        }

        Fazenda fazenda = jogador.getFazenda();

        switch (item) {
            case BALDE -> {
                if (fazenda.isTemBalde()) throw new IllegalStateException("Você já possui um balde.");
                jogador.descontarDinheiro(item.getPreco());
                fazenda.setTemBalde(true);
            }
            case AQUECEDOR -> {
                if (construcao == null) throw new IllegalArgumentException("Escolha uma construção.");
                if (construcao.isAquecedorInstalado()) {
                    throw new IllegalStateException("Essa construção já tem aquecedor.");
                }
                jogador.descontarDinheiro(item.getPreco());
                construcao.setAquecedorInstalado(true);
            }
            case TESOURA -> {
                if (fazenda.isTemTesoura()) throw new IllegalStateException("Você já possui uma tesoura.");
                jogador.descontarDinheiro(item.getPreco());
                fazenda.setTemTesoura(true);
            }
        }
        jogadorRepository.save(jogador);
    }
}