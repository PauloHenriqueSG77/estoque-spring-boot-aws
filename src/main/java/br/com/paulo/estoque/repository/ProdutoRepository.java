package br.com.paulo.estoque.repository;

import br.com.paulo.estoque.model.Produto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    @Query("select p from Produto p where p.quantidade <= p.estoqueMinimo")
    List<Produto> findEstoqueBaixo();

    /**
     * Baixa atômica: o banco confere o saldo e subtrai numa operação só.
     * Duas saídas simultâneas não leem o mesmo saldo antigo.
     * Retorna 1 se baixou; 0 se não há saldo (ou o produto não existe).
     * Consulta parametrizada: nenhum texto do usuário entra no SQL.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Produto p set p.quantidade = p.quantidade - :quantidade "
            + "where p.id = :id and p.quantidade >= :quantidade")
    int baixarEstoque(@Param("id") Long id, @Param("quantidade") int quantidade);

    /** Entrada atômica: soma sem ler o saldo antes. Retorna linhas alteradas. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Produto p set p.quantidade = p.quantidade + :quantidade where p.id = :id")
    int aumentarEstoque(@Param("id") Long id, @Param("quantidade") int quantidade);
}
