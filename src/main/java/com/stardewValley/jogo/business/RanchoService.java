package com.stardewValley.jogo.business;

import com.stardewValley.jogo.business.util.CalculadoraComercial;
import com.stardewValley.jogo.infrastructure.entity.Animal;
import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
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
}