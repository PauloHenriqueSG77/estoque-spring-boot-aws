package br.com.paulo.estoque.controller;
import br.com.paulo.estoque.dto.*; import br.com.paulo.estoque.model.Produto;
import br.com.paulo.estoque.service.ProdutoService;
import jakarta.validation.Valid; import org.springframework.http.*;
import org.springframework.web.bind.annotation.*; import java.util.List;
// API REST: /api/produtos
@RestController @RequestMapping("/api/produtos")
public class ProdutoController{
 private final ProdutoService s; public ProdutoController(ProdutoService s){this.s=s;}
 @GetMapping public List<Produto> listar(){return s.listar();}
 @GetMapping("/{id}") public Produto buscar(@PathVariable Long id){return s.buscar(id);}
 @GetMapping("/estoque-baixo") public List<Produto> baixo(){return s.estoqueBaixo();}
 @PostMapping public ResponseEntity<Produto> criar(@Valid @RequestBody ProdutoRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(s.criar(r));}
 @PutMapping("/{id}") public Produto atualizar(@PathVariable Long id,@Valid @RequestBody ProdutoRequest r){return s.atualizar(id,r);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> apagar(@PathVariable Long id){s.apagar(id); return ResponseEntity.noContent().build();}
 @PostMapping("/{id}/entrada") public Produto entrada(@PathVariable Long id,@Valid @RequestBody MovimentoRequest r){return s.entrada(id,r.quantidade());}
 @PostMapping("/{id}/saida") public Produto saida(@PathVariable Long id,@Valid @RequestBody MovimentoRequest r){return s.saida(id,r.quantidade());}
}
