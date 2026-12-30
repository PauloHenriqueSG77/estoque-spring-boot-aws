package br.com.paulo.estoque.service;

import br.com.paulo.estoque.dto.ProdutoRequest;
import br.com.paulo.estoque.model.Movimento;
import br.com.paulo.estoque.model.Produto;
import br.com.paulo.estoque.repository.MovimentoRepository;
import br.com.paulo.estoque.repository.ProdutoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Regras do estoque, separadas do controller.
 *
 * Concorrência: entrada e saída usam UPDATE atômico no banco, nunca
 * "ler saldo, conferir, gravar". Saída sem saldo altera 0 linhas e vira
 * 409 Conflict, sem gravar movimento. Saldo e histórico mudam juntos,
 * na mesma transação: ou os dois, ou nenhum.
 */
@Service
public class ProdutoService {

    private final ProdutoRepository produtos;
    private final MovimentoRepository movimentos;

    public ProdutoService(ProdutoRepository produtos, MovimentoRepository movimentos) {
        this.produtos = produtos;
        this.movimentos = movimentos;
    }

    public List<Produto> listar() {
        return produtos.findAll();
    }

    public Produto buscar(Long id) {
        return produtos.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    @Transactional
    public Produto criar(ProdutoRequest pedido) {
        if (produtos.existsByNomeIgnoreCase(pedido.nome().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto já existe");
        }
        return produtos.save(new Produto(
                pedido.nome().trim(), pedido.quantidade(), pedido.estoqueMinimo()));
    }

    @Transactional
    public Produto atualizar(Long id, ProdutoRequest pedido) {
        Produto produto = buscar(id);
        if (produtos.existsByNomeIgnoreCaseAndIdNot(pedido.nome().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto já existe");
        }
        produto.setNome(pedido.nome().trim());
        produto.setEstoqueMinimo(pedido.estoqueMinimo());
        return produtos.save(produto);
    }

    @Transactional
    public void apagar(Long id) {
        produtos.delete(buscar(id));
    }

    @Transactional
    public Produto entrada(Long id, int quantidade) {
        validarQuantidade(quantidade);
        int linhas = produtos.aumentarEstoque(id, quantidade);
        if (linhas == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
        }
        Produto produto = buscar(id);
        movimentos.save(new Movimento(produto, Movimento.Tipo.ENTRADA, quantidade));
        return produto;
    }

    @Transactional
    public Produto saida(Long id, int quantidade) {
        validarQuantidade(quantidade);
        int linhas = produtos.baixarEstoque(id, quantidade);
        if (linhas == 0) {
            // 0 linhas: ou não existe, ou o saldo não cobre a saída.
            if (!produtos.existsById(id)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente");
        }
        Produto produto = buscar(id);
        movimentos.save(new Movimento(produto, Movimento.Tipo.SAIDA, quantidade));
        return produto;
    }

    public List<Produto> estoqueBaixo() {
        return produtos.findEstoqueBaixo();
    }

    public List<Movimento> historico(Long produtoId) {
        buscar(produtoId);
        return movimentos.findByProdutoIdOrderByIdAsc(produtoId);
    }

    private void validarQuantidade(int quantidade) {
        if (quantidade <= 0 || quantidade > 1_000_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade inválida");
        }
    }
}
