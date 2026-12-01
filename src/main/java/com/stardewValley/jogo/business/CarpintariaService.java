package com.stardewValley.jogo.business;

import com.stardewValley.jogo.infrastructure.entity.Construcao;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.enums.TipoConstrucao;
import com.stardewValley.jogo.infrastructure.repository.JogadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
/**
 * Serviço responsável pelas regras de negócio da Carpintaria,
 * incluindo consulta de catálogo, construção de novas estruturas e upgrades de nível.
 */
@Service
public class CarpintariaService {

    @Autowired
    private JogadorRepository jogadorRepository;
    /**
     * Retorna o catálogo completo de tipos de construção disponíveis.
     *
     * @return lista com todos os valores de {@link TipoConstrucao}
     */
    public List<TipoConstrucao> getCatalogo() {
        return Arrays.asList(TipoConstrucao.values());
    }
    /**
     * Determina o próximo nível de aprimoramento para um tipo de construção.
     *
     * @param tipoAtual tipo atual da construção
     * @return próximo {@link TipoConstrucao} disponível, ou {@code null} se já estiver no nível máximo
     */
    public TipoConstrucao getProximoNivel(TipoConstrucao tipoAtual) {
        if (tipoAtual == TipoConstrucao.CELEIRO_LUXO || tipoAtual == TipoConstrucao.GALINHEIRO_LUXO) {
            return null;
        }
        TipoConstrucao[] valores = TipoConstrucao.values();
        for (int i = 0; i < valores.length - 1; i++) {
            if (valores[i] == tipoAtual) {
                return valores[i + 1];
            }
        }
        return null;
    }
    /**
     * Constrói uma nova construção na fazenda do jogador, descontando o custo
     * correspondente e salvando o estado atualizado.
     *
     * @param jogador jogador que solicita a construção
     * @param tipo    tipo da construção a ser edificada
     * @throws IllegalArgumentException se o jogador ou o tipo forem nulos
     * @throws IllegalStateException    se o saldo do jogador for insuficiente
     */
    @Transactional
    public void construir(Jogador jogador, TipoConstrucao tipo) {
        if (jogador == null || tipo == null) {
            throw new IllegalArgumentException("Jogador ou tipo de construção inválidos.");
        }

        jogador.descontarDinheiro(tipo.getValor());

        Construcao novaConstrucao = new Construcao(tipo);
        jogador.getFazenda().adicionarConstrucao(novaConstrucao);

        jogadorRepository.save(jogador);
    }
    /**
     * Aprimora uma construção existente para o seu próximo nível, descontando o valor
     * do upgrade e persistindo a alteração.
     *
     * @param jogador    jogador proprietário da construção
     * @param construcao construção a ser aprimorada
     * @throws IllegalArgumentException se o jogador ou a construção forem nulos
     * @throws IllegalStateException    se a construção já estiver no nível máximo ou não houver saldo suficiente
     */
    @Transactional
    public void aprimorar(Jogador jogador, Construcao construcao) {
        if (jogador == null || construcao == null) {
            throw new IllegalArgumentException("Jogador ou construção inválidos.");
        }

        TipoConstrucao proximoNivel = getProximoNivel(construcao.getTipo());
        if (proximoNivel == null) {
            throw new IllegalStateException("Esta construção já está no nível máximo!");
        }

        jogador.descontarDinheiro(proximoNivel.getValor());
        construcao.setTipo(proximoNivel);

        jogadorRepository.save(jogador);
    }
}
