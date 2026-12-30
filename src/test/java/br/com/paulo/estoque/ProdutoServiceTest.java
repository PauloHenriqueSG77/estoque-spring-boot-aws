package br.com.paulo.estoque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.paulo.estoque.dto.ProdutoRequest;
import br.com.paulo.estoque.model.Movimento;
import br.com.paulo.estoque.repository.MovimentoRepository;
import br.com.paulo.estoque.repository.ProdutoRepository;
import br.com.paulo.estoque.service.ProdutoService;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Testes das regras principais, incluindo a saída simultânea. */
@SpringBootTest
class ProdutoServiceTest {

    @Autowired ProdutoService service;
    @Autowired ProdutoRepository produtos;
    @Autowired MovimentoRepository movimentos;

    @BeforeEach
    void limpar() {
        movimentos.deleteAll();
        produtos.deleteAll();
    }

    @Test
    void entradaSaidaEBaixo() {
        var produto = service.criar(new ProdutoRequest("Parafuso", 10, 5));
        produto = service.entrada(produto.getId(), 5);
        assertEquals(15, produto.getQuantidade());
        produto = service.saida(produto.getId(), 12);
        assertEquals(3, produto.getQuantidade());
        assertTrue(produto.isEstoqueBaixo());
        assertEquals(2, service.historico(produto.getId()).size());
    }

    @Test
    void saidaMaiorQueEstoqueRetorna409SemGravarMovimento() {
        var produto = service.criar(new ProdutoRequest("Luva", 2, 1));
        var erro = assertThrows(ResponseStatusException.class,
                () -> service.saida(produto.getId(), 99));
        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        assertEquals(2, service.buscar(produto.getId()).getQuantidade());
        assertTrue(service.historico(produto.getId()).isEmpty());
    }

    @Test
    void saidaDeProdutoInexistenteRetorna404() {
        var erro = assertThrows(ResponseStatusException.class,
                () -> service.saida(999_999L, 1));
        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void quantidadeInvalidaEhRecusada() {
        var produto = service.criar(new ProdutoRequest("Porca", 10, 1));
        assertThrows(ResponseStatusException.class,
                () -> service.saida(produto.getId(), 0));
        assertThrows(ResponseStatusException.class,
                () -> service.entrada(produto.getId(), -5));
    }

    /**
     * Vinte saídas de 10 ao mesmo tempo sobre saldo 100. O teste não fixa
     * quantas passam; exige as invariantes: saldo nunca negativo, toda
     * recusa é 409 e saldo final + saídas do histórico = saldo inicial.
     */
    @Test
    void saidasSimultaneasNuncaDeixamSaldoNegativo() throws Exception {
        int saldoInicial = 100;
        int porSaida = 10;
        int tentativas = 20;
        var produto = service.criar(new ProdutoRequest("Arruela", saldoInicial, 5));
        Long id = produto.getId();

        ExecutorService pool = Executors.newFixedThreadPool(tentativas);
        CountDownLatch largada = new CountDownLatch(1);
        try {
            List<Callable<Boolean>> tarefas = new java.util.ArrayList<>();
            for (int i = 0; i < tentativas; i++) {
                tarefas.add(() -> {
                    largada.await();
                    try {
                        service.saida(id, porSaida);
                        return true;
                    } catch (ResponseStatusException e) {
                        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
                        return false;
                    }
                });
            }
            List<Future<Boolean>> futuros = new java.util.ArrayList<>();
            for (Callable<Boolean> tarefa : tarefas) {
                futuros.add(pool.submit(tarefa));
            }
            largada.countDown();

            long sucessos = 0;
            for (Future<Boolean> futuro : futuros) {
                if (futuro.get(30, TimeUnit.SECONDS)) {
                    sucessos++;
                }
            }

            int saldoFinal = service.buscar(id).getQuantidade();
            long saidasNoHistorico = movimentos.somarPorTipo(id, Movimento.Tipo.SAIDA);

            assertTrue(saldoFinal >= 0, "saldo nunca pode ficar negativo");
            assertEquals(saldoInicial, saldoFinal + saidasNoHistorico,
                    "saldo final + histórico de saídas tem que fechar com o inicial");
            assertEquals(sucessos * porSaida, saidasNoHistorico,
                    "histórico só registra saída que realmente baixou o saldo");
        } finally {
            pool.shutdownNow();
        }
    }
}
