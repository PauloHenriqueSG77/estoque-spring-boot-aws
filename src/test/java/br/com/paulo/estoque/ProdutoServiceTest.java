package br.com.paulo.estoque;
import br.com.paulo.estoque.dto.*; import br.com.paulo.estoque.repository.ProdutoRepository;
import br.com.paulo.estoque.service.ProdutoService;
import org.junit.jupiter.api.Test; import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;
// Testes das regras principais
@SpringBootTest class ProdutoServiceTest{
 @Autowired ProdutoService s; @Autowired ProdutoRepository repo;
 @Test void entradaSaidaEBaixo(){var p=s.criar(new ProdutoRequest("Parafuso",10,5)); p=s.entrada(p.getId(),5); assertEquals(15,p.getQuantidade()); p=s.saida(p.getId(),12); assertEquals(3,p.getQuantidade()); assertTrue(p.isEstoqueBaixo());}
 @Test void saidaMaiorQueEstoqueFalha(){var p=s.criar(new ProdutoRequest("Luva",2,1)); assertThrows(Exception.class,()->s.saida(p.getId(),99));}
}
