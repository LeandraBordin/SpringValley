package com.stardewValley.jogo.business.converter;

import com.stardewValley.jogo.business.dto.JogadorResumoDTO;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import org.springframework.stereotype.Component;
/**
 * Componente responsável por converter entidades {@link Jogador}
 * em objetos de transferência de dados (DTOs).
 */
@Component
public class JogadorConverter {
    /**
     * Converte uma entidade {@link Jogador} em seu DTO de resumo.
     *
     * @param jogador entidade a ser convertida
     * @return {@link JogadorResumoDTO} correspondente
     */
    public JogadorResumoDTO converterParaJogadorResumoDTO(Jogador jogador) {
        return new JogadorResumoDTO(
                jogador.getId(),
                jogador.getNome(),
                jogador.getDinheiro(),
                jogador.getFazenda().getId(),
                jogador.getFazenda().getNome()
        );
    }
}
