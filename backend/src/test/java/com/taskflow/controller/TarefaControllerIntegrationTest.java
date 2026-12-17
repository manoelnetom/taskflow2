package com.taskflow.controller;

import com.taskflow.repository.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TarefaControllerIntegrationTest {

    private static final String URL = "/api/tarefas";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TarefaRepository tarefaRepository;

    @BeforeEach
    void limparBanco() {
        tarefaRepository.deleteAll();
    }

    // ---- US1: cadastrar e listar ----

    @Test
    void listarSemTarefasRetornaListaVazia() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void cadastrarTarefaValidaRetorna201() throws Exception {
        cadastrar("{\"titulo\":\"Comprar pão\",\"descricao\":\"Na padaria\"}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/tarefas/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Comprar pão"))
                .andExpect(jsonPath("$.descricao").value("Na padaria"))
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.dataCriacao").isNotEmpty());
    }

    @Test
    void cadastrarRemoveEspacosDasExtremidades() throws Exception {
        cadastrar("{\"titulo\":\"  Comprar pão  \",\"descricao\":\"   \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Comprar pão"))
                .andExpect(jsonPath("$.descricao").value(nullValue()));
    }

    @Test
    void cadastrarSemTituloRetorna400() throws Exception {
        cadastrar("{\"descricao\":\"Sem título\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("titulo"));
    }

    @Test
    void cadastrarComTituloVazioRetorna400() throws Exception {
        cadastrar("{\"titulo\":\"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("titulo"));
    }

    @Test
    void cadastrarComTituloSomenteEspacosRetorna400() throws Exception {
        cadastrar("{\"titulo\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros[0].campo").value("titulo"));
    }

    @Test
    void cadastrarComTituloDe100CaracteresRetorna201() throws Exception {
        cadastrar(corpo("a".repeat(100), null)).andExpect(status().isCreated());
    }

    @Test
    void cadastrarComTituloDe101CaracteresRetorna400() throws Exception {
        cadastrar(corpo("a".repeat(101), null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("titulo"));
    }

    @Test
    void cadastrarComDescricaoDe500CaracteresRetorna201() throws Exception {
        cadastrar(corpo("Tarefa", "d".repeat(500))).andExpect(status().isCreated());
    }

    @Test
    void cadastrarComDescricaoDe501CaracteresRetorna400() throws Exception {
        cadastrar(corpo("Tarefa", "d".repeat(501)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("descricao"));
    }

    @Test
    void cadastrarIgnoraStatusEnviadoPeloCliente() throws Exception {
        cadastrar("{\"titulo\":\"Tarefa\",\"status\":\"CONCLUIDA\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void cadastrarComJsonMalformadoRetorna400() throws Exception {
        cadastrar("{titulo:")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição inválido"));
    }

    @Test
    void listarRetornaTarefaMaisRecentePrimeiro() throws Exception {
        cadastrar(corpo("Primeira", null)).andExpect(status().isCreated());
        cadastrar(corpo("Segunda", null)).andExpect(status().isCreated());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].titulo").value("Segunda"))
                .andExpect(jsonPath("$[1].titulo").value("Primeira"));
    }

    // ---- US2: concluir ----

    @Test
    void concluirTarefaPendenteRetorna200EPersiste() throws Exception {
        long id = cadastrarERetornarId("Estudar");

        mockMvc.perform(patch(URL + "/" + id + "/concluir"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("CONCLUIDA"));

        mockMvc.perform(get(URL))
                .andExpect(jsonPath("$[0].status").value("CONCLUIDA"));
    }

    @Test
    void concluirTarefaJaConcluidaRetorna409() throws Exception {
        long id = cadastrarERetornarId("Estudar");
        mockMvc.perform(patch(URL + "/" + id + "/concluir")).andExpect(status().isOk());

        mockMvc.perform(patch(URL + "/" + id + "/concluir"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Tarefa já está concluída"));
    }

    @Test
    void concluirTarefaInexistenteRetorna404() throws Exception {
        mockMvc.perform(patch(URL + "/999/concluir"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Tarefa não encontrada"));
    }

    @Test
    void concluirComIdInvalidoRetorna400() throws Exception {
        mockMvc.perform(patch(URL + "/abc/concluir"))
                .andExpect(status().isBadRequest());
    }

    // ---- US3: excluir ----

    @Test
    void excluirTarefaExistenteRetorna204ERemoveDefinitivamente() throws Exception {
        long id = cadastrarERetornarId("Estudar");

        mockMvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get(URL))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void excluirTarefaInexistenteRetorna404() throws Exception {
        long id = cadastrarERetornarId("Estudar");
        mockMvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent());

        mockMvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Tarefa não encontrada"));
    }

    @Test
    void excluirComIdInvalidoRetorna400() throws Exception {
        mockMvc.perform(delete(URL + "/abc"))
                .andExpect(status().isBadRequest());
    }

    // ---- Erros HTTP do framework (Constituição VI) ----

    @Test
    void metodoNaoSuportadoEmRecursoRetorna405() throws Exception {
        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.mensagem").value("Método HTTP não suportado"));
    }

    @Test
    void metodoNaoSuportadoNaColecaoRetorna405() throws Exception {
        mockMvc.perform(put(URL))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void tipoDeConteudoNaoSuportadoRetorna415() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("Comprar pão"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.mensagem").value("Tipo de conteúdo não suportado"));
    }

    @Test
    void cadastrarSemAceitarJsonRetorna406ENaoGravaTarefa() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.TEXT_PLAIN)
                        .content("{\"titulo\":\"Comprar pão\"}"))
                .andExpect(status().isNotAcceptable())
                .andExpect(header().doesNotExist("Location"));

        assertThat(tarefaRepository.count()).isZero();
    }

    @Test
    void listarSemAceitarJsonRetorna406ComHeaderAcceptUnico() throws Exception {
        mockMvc.perform(get(URL).accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotAcceptable())
                .andExpect(header().stringValues("Accept", "application/json"))
                .andExpect(content().string(""));
    }

    @Test
    void rotaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Recurso não encontrado"));
    }

    // ---- utilitários ----

    private long cadastrarERetornarId(String titulo) throws Exception {
        String location = cadastrar(corpo(titulo, null))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
    }

    private ResultActions cadastrar(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String corpo(String titulo, String descricao) {
        String campoDescricao = descricao == null ? "" : ",\"descricao\":\"" + descricao + "\"";
        return "{\"titulo\":\"" + titulo + "\"" + campoDescricao + "}";
    }
}
