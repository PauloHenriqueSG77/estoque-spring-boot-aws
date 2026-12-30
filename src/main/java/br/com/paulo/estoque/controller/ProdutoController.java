package br.com.paulo.estoque.controller;

import br.com.paulo.estoque.dto.MovimentoRequest;
import br.com.paulo.estoque.dto.ProdutoRequest;
import br.com.paulo.estoque.model.Produto;
import br.com.paulo.estoque.service.ProdutoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST: /api/produtos. Só recebe, valida formato e delega ao service. */
@Validated
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Produto> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Produto buscar(@PathVariable @Positive Long id) {
        return service.buscar(id);
    }

    @GetMapping("/estoque-baixo")
    public List<Produto> estoqueBaixo() {
        return service.estoqueBaixo();
    }

    @PostMapping
    public ResponseEntity<Produto> criar(@Valid @RequestBody ProdutoRequest pedido) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(pedido));
    }

    @PutMapping("/{id}")
    public Produto atualizar(@PathVariable @Positive Long id,
                             @Valid @RequestBody ProdutoRequest pedido) {
        return service.atualizar(id, pedido);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable @Positive Long id) {
        service.apagar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/entrada")
    public Produto entrada(@PathVariable @Positive Long id,
                           @Valid @RequestBody MovimentoRequest pedido) {
        return service.entrada(id, pedido.quantidade());
    }

    @PostMapping("/{id}/saida")
    public Produto saida(@PathVariable @Positive Long id,
                         @Valid @RequestBody MovimentoRequest pedido) {
        return service.saida(id, pedido.quantidade());
    }
}
