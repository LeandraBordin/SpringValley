package com.stardewValley.jogo.business;
import com.stardewValley.jogo.business.util.CalculadoraComercial;
import com.stardewValley.jogo.infrastructure.entity.ItemEstoque;
import com.stardewValley.jogo.infrastructure.entity.Jogador;
import com.stardewValley.jogo.infrastructure.enums.Estacoes;
import com.stardewValley.jogo.infrastructure.enums.TipoPlanta;
import com.stardewValley.jogo.infrastructure.repository.JogadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;

/**
 * Serviço responsável pelas regras de negócio do Armazém,
 * gerenciando o catálogo de sementes, compras e vendas de itens do estoque.
 */
@Service
public class ArmazemService {

    @Autowired
    private JogadorRepository jogadorRepository;
    /**
     * Retorna o catálogo completo de sementes disponíveis no jogo.
     *
     * @return lista com todos os valores de {@link TipoPlanta}
     */
    public List<TipoPlanta> getCatalogo() {
        return Arrays.asList(TipoPlanta.values());
    }
    /**
     * Retorna o catálogo de sementes compatíveis com uma estação específica.
     *
     * @param estacao estação desejada para filtragem
     * @return lista de {@link TipoPlanta} cultiváveis na estação informada
     * @throws IllegalArgumentException se a estação for nula
     */
    public List<TipoPlanta> getCatalogoPorEstacao(Estacoes estacao) {
        if (estacao == null) {
            throw new IllegalArgumentException("A estação não pode ser nula.");
        }
        return Arrays.stream(TipoPlanta.values())
                .filter(planta -> planta.getEstacao().contains(estacao))
                .toList();
    }
    /**
     * Efetua a compra de sementes, descontando o valor total do saldo do jogador,
     * adicionando as sementes ao estoque da fazenda e persistindo o estado.
     *
     * @param jogador    jogador comprador
     * @param planta     tipo de semente a ser comprada
     * @param quantidade quantidade de sementes
     * @throws IllegalArgumentException se jogador, planta ou quantidade forem inválidos
     * @throws IllegalStateException    se o jogador não possuir saldo suficiente
     */
    @Transactional
    public void comprar(Jogador jogador, TipoPlanta planta, int quantidade) {
        if (jogador == null || planta == null) {
            throw new IllegalArgumentException("Jogador ou planta inválidos.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        int totalAPagar = CalculadoraComercial.calcularTotalCompra(planta, quantidade);

        jogador.descontarDinheiro(totalAPagar);

        jogador.getFazenda().adicionarSementeEstoque(planta, quantidade);

        jogadorRepository.save(jogador);
    }
    /**
     * Efetua a venda de itens presentes no estoque da fazenda, atualizando ou removendo
     * o registro do estoque, creditando o valor ao jogador e persistindo as alterações.
     *
     * @param jogador         jogador vendedor
     * @param itemSelecionado item do estoque a ser vendido
     * @param quantidade      quantidade a ser vendida
     * @throws IllegalArgumentException se o item não existir no estoque ou os parâmetros forem inválidos
     * @throws IllegalStateException    se a quantidade disponível no estoque for insuficiente
     */
    @Transactional
    public void vender(Jogador jogador, ItemEstoque itemSelecionado, int quantidade) {
        if (itemSelecionado == null || quantidade <= 0) {
            throw new IllegalArgumentException("Item ou quantidade inválida para venda.");
        }

        List<ItemEstoque> estoque = jogador.getFazenda().getEstoque();

        ItemEstoque itemNoEstoque = estoque.stream()
                .filter(item -> item.getNome().equals(itemSelecionado.getNome()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado no estoque."));

        if (itemNoEstoque.getQuantidade() < quantidade) {
            throw new IllegalStateException("Quantidade insuficiente no estoque para vender.");
        }

        int totalRecebido = itemNoEstoque.getValorVenda() * quantidade;

        if (itemNoEstoque.getQuantidade() == quantidade) {
            estoque.remove(itemNoEstoque);
        } else {
            itemNoEstoque.setQuantidade(itemNoEstoque.getQuantidade() - quantidade);
        }

        jogador.adicionarDinheiro(totalRecebido);
        jogadorRepository.save(jogador);

    }
}
