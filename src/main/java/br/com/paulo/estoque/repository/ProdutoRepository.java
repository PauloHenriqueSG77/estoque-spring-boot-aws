package br.com.paulo.estoque.repository;
import br.com.paulo.estoque.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProdutoRepository extends JpaRepository<Produto,Long>{boolean existsByNomeIgnoreCase(String nome); List<Produto> findByQuantidadeLessThanEqual(int limite);}
