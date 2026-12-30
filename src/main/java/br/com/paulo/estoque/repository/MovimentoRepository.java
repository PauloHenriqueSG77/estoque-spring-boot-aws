package br.com.paulo.estoque.repository;

import br.com.paulo.estoque.model.Movimento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimentoRepository extends JpaRepository<Movimento, Long> {

    List<Movimento> findByProdutoIdOrderByIdAsc(Long produtoId);

    @Query("select coalesce(sum(m.quantidade), 0) from Movimento m "
            + "where m.produto.id = :produtoId and m.tipo = :tipo")
    long somarPorTipo(@Param("produtoId") Long produtoId, @Param("tipo") Movimento.Tipo tipo);
}
