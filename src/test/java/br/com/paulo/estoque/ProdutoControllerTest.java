package br.com.paulo.estoque;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.paulo.estoque.repository.MovimentoRepository;
import br.com.paulo.estoque.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Validação de entrada e erro genérico na borda HTTP. */
@SpringBootTest
@AutoConfigureMockMvc
class ProdutoControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ProdutoRepository produtos;
    @Autowired MovimentoRepository movimentos;

    @BeforeEach
    void limpar() {
        movimentos.deleteAll();
        produtos.deleteAll();
    }

    @Test
    void entradaInvalidaRetorna400Generico() throws Exception {
        mvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"quantidade\":-1,\"estoqueMinimo\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Dados inválidos"));
    }

    @Test
    void saidaSemSaldoRetorna409() throws Exception {
        String criado = mvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cabo\",\"quantidade\":1,\"estoqueMinimo\":0}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(criado).get("id").asLong();

        mvc.perform(post("/api/produtos/" + id + "/saida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":5}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Estoque insuficiente"));
    }
}
