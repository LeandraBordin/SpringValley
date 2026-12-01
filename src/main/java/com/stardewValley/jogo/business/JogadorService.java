package com.stardewValley.jogo.business;
import com.stardewValley.jogo.business.builder.JogadorBuilder;
import com.stardewValley.jogo.business.converter.JogadorConverter;
import org.springframework.transaction.annotation.Transactional;
import com.stardewValley.jogo.business.dto.CriarJogadorDTO;
import com.stardewValley.jogo.business.dto.JogadorResumoDTO;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.repository.JogadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * Serviço responsável pelo gerenciamento de saves ({@link Jogador}),
 * controlando criação, limite máximo de jogadores, listagem, carregamento,
 * persistência de progresso e exclusão.
 */
@Service
public class JogadorService {
    private static final int LIMITE_JOGADORES = 3;

    @Autowired
    private JogadorRepository jogadorRepository;
    @Autowired
    private JogadorConverter jogadorConverter;
    /**
     * Cria e persiste um novo jogador após validar o limite de saves permitidos.
     *
     * @param dto dados de entrada contendo nome do jogador e nome da fazenda
     * @return {@link JogadorResumoDTO} representando o jogador recém-criado
     * @throws IllegalStateException se o limite máximo de jogadores já tiver sido atingido
     */
    @Transactional
    public JogadorResumoDTO criarJogador(CriarJogadorDTO dto) {
       verificarLimiteJogadores();
        Jogador jogador = new JogadorBuilder().Nome(dto.getNomeJogador()).Fazenda(dto.getNomeFazenda()).build();
        jogador = jogadorRepository.save(jogador);

        return jogadorConverter.converterParaJogadorResumoDTO(jogador);
    }
    /**
     * Verifica se a quantidade atual de saves cadastrados atingiu o limite máximo.
     *
     * @throws IllegalStateException se o total de jogadores for maior ou igual a {@value #LIMITE_JOGADORES}
     */
    @Transactional
    public void verificarLimiteJogadores() {
        if (jogadorRepository.count() >= LIMITE_JOGADORES) {
            throw new IllegalStateException("Limite de jogadores atingido!");
        }
    }
    /**
     * Lista todos os saves cadastrados em formato resumido.
     *
     * @return lista de {@link JogadorResumoDTO}
     */
    @Transactional(readOnly = true)
    public List<JogadorResumoDTO> listarSaves() {
        return jogadorRepository.findAll().stream()
                .map(j -> new JogadorResumoDTO(
                        j.getId(),
                        j.getNome(),
                        j.getDinheiro(),
                        j.getFazenda().getId(),
                        j.getFazenda().getNome()
                ))
                .toList();
    }
    /**
     * Carrega um jogador pelo ID inicializando previamente suas coleções lazy
     * (plantas, estoque, sementes, construções e animais) para uso fora da transação.
     *
     * @param id identificador único do jogador
     * @return instância completa de {@link Jogador}
     * @throws IllegalArgumentException se nenhum jogador for encontrado com o ID informado
     */
    @Transactional(readOnly = true)
    public Jogador carregarJogador(Long id) {
        Jogador jogador = jogadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Jogador não encontrado."));

        jogador.getFazenda().getPlantasPlantadas().size();
        jogador.getFazenda().getEstoque().size();
        jogador.getFazenda().getEstoqueSementes().size();
        jogador.getFazenda().getConstrucoes().forEach(c -> c.getAnimais().size());

        return jogador;
    }
    /**
     * Persiste o estado atual do jogador e de sua fazenda no banco de dados.
     *
     * @param jogador instância de {@link Jogador} a ser salva
     * @throws IllegalArgumentException se o jogador for nulo
     */
    @Transactional
    public void salvarProgresso(Jogador jogador) {
        if (jogador == null) {
            throw new IllegalArgumentException("Jogador inválido para salvar.");
        }
        jogadorRepository.save(jogador);
    }
    /**
     * Exclui permanentemente um save pelo seu identificador.
     *
     * @param id identificador único do jogador a ser removido
     * @throws IllegalArgumentException se o save não existir
     */
    @Transactional
    public void deletarSave(Long id) {
        if (!jogadorRepository.existsById(id)) {
            throw new IllegalArgumentException("Save não encontrado para exclusão.");
        }
        jogadorRepository.deleteById(id);
    }
}
