package br.com.paulo.estoque.service;
import br.com.paulo.estoque.dto.*; import br.com.paulo.estoque.model.Produto;
import br.com.paulo.estoque.repository.ProdutoRepository;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
// Regras do estoque, separadas do controller
@Service public class ProdutoService{
 private final ProdutoRepository repo; public ProdutoService(ProdutoRepository r){repo=r;}
 public List<Produto> listar(){return repo.findAll();}
 public Produto buscar(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Produto não encontrado"));}
 public Produto criar(ProdutoRequest r){if(repo.existsByNomeIgnoreCase(r.nome())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Produto já existe"); return repo.save(new Produto(r.nome(),r.quantidade(),r.estoqueMinimo()));}
 public Produto atualizar(Long id,ProdutoRequest r){Produto p=buscar(id); p.setNome(r.nome()); p.setEstoqueMinimo(r.estoqueMinimo()); return repo.save(p);}
 public void apagar(Long id){repo.delete(buscar(id));}
 public Produto entrada(Long id,int q){Produto p=buscar(id); p.movimentar(q); return repo.save(p);}
 public Produto saida(Long id,int q){Produto p=buscar(id); try{p.movimentar(-q);}catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,e.getMessage());} return repo.save(p);}
 public List<Produto> estoqueBaixo(){return repo.findAll().stream().filter(Produto::isEstoqueBaixo).toList();}
}
