package com.stardewValley.jogo.infrastructure.repository;

import com.stardewValley.jogo.infrastructure.entity.Jogador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório responsável pela persistência da entidade {@link Jogador}.
 * <p>
 * Atua como ponto único de acesso ao banco de dados para o estado do jogo,
 * centralizando a atualização das entidades associadas ao jogador por meio
 * do relacionamento em cascata.
 * </p>
 */
@Repository
public interface JogadorRepository extends JpaRepository<Jogador,Long> {
}
