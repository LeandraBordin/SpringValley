package com.stardewValley.jogo.business.factory;

import com.stardewValley.jogo.infrastructure.entity.Planta;
import com.stardewValley.jogo.infrastructure.enums.Estacoes;
import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import org.springframework.stereotype.Component;
/**
 * Fábrica responsável pela criação de instâncias de {@link Planta},
 * validando a nulidade do tipo e a compatibilidade com a estação atual.
 */
@Component
public class PlantaFactory {
    /**
     * Cria uma nova instância de {@link Planta} após validar o tipo e a estação informados.
     *
     * @param tipoPlanta   tipo da planta a ser criada
     * @param estacaoAtual estação atual da fazenda para verificação de compatibilidade (pode ser nula)
     * @return nova instância de {@link Planta}
     * @throws IllegalArgumentException se {@code tipoPlanta} for nulo
     * @throws IllegalStateException    se {@code estacaoAtual} não for compatível com a planta
     */
    public Planta criarPlanta(TipoPlanta tipoPlanta, Estacoes estacaoAtual) {
        if (tipoPlanta == null) {
            throw new IllegalArgumentException("Tipo de planta não pode ser nulo.");
        }
        if (estacaoAtual != null && !tipoPlanta.getEstacao().contains(estacaoAtual)) {
            throw new IllegalStateException(
                    "Essa planta não pode ser plantada na estação atual: " + estacaoAtual
            );
        }
        return new Planta(tipoPlanta);
    }
}
