package com.taskflow.service;

import com.taskflow.dto.TarefaRequest;
import com.taskflow.dto.TarefaResponse;
import com.taskflow.entity.StatusTarefa;
import com.taskflow.entity.Tarefa;
import com.taskflow.exception.TarefaJaConcluidaException;
import com.taskflow.exception.TarefaNaoEncontradaException;
import com.taskflow.repository.TarefaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    void criarDeveSalvarTarefaPendenteComDataDeCriacao() {
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        TarefaResponse resposta = tarefaService.criar(new TarefaRequest("Comprar pão", "Na padaria"));

        ArgumentCaptor<Tarefa> captor = ArgumentCaptor.forClass(Tarefa.class);
        verify(tarefaRepository).save(captor.capture());
        Tarefa salva = captor.getValue();
        assertThat(salva.getTitulo()).isEqualTo("Comprar pão");
        assertThat(salva.getDescricao()).isEqualTo("Na padaria");
        assertThat(salva.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
        assertThat(salva.getDataCriacao()).isNotNull();
        assertThat(resposta.status()).isEqualTo(StatusTarefa.PENDENTE);
    }

    @Test
    void listarDeveRetornarTarefasNaOrdemDoRepositorio() {
        Tarefa recente = new Tarefa("Recente", null);
        Tarefa antiga = new Tarefa("Antiga", null);
        when(tarefaRepository.findAllByOrderByDataCriacaoDescIdDesc()).thenReturn(List.of(recente, antiga));

        List<TarefaResponse> tarefas = tarefaService.listar();

        assertThat(tarefas).extracting(TarefaResponse::titulo).containsExactly("Recente", "Antiga");
    }

    @Test
    void concluirDeveAlterarTarefaPendenteParaConcluida() {
        Tarefa tarefa = new Tarefa("Estudar", null);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));
        when(tarefaRepository.save(tarefa)).thenReturn(tarefa);

        TarefaResponse resposta = tarefaService.concluir(1L);

        assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
        assertThat(resposta.status()).isEqualTo(StatusTarefa.CONCLUIDA);
    }

    @Test
    void concluirTarefaJaConcluidaDeveLancarExcecao() {
        Tarefa tarefa = new Tarefa("Estudar", null);
        tarefa.concluir();
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));

        assertThatThrownBy(() -> tarefaService.concluir(1L)).isInstanceOf(TarefaJaConcluidaException.class);
        assertThat(tarefa.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    void concluirTarefaInexistenteDeveLancarExcecao() {
        when(tarefaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarefaService.concluir(99L)).isInstanceOf(TarefaNaoEncontradaException.class);
    }

    @Test
    void excluirDeveRemoverTarefaExistente() {
        Tarefa tarefa = new Tarefa("Estudar", null);
        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));

        tarefaService.excluir(1L);

        verify(tarefaRepository).delete(tarefa);
    }

    @Test
    void excluirTarefaInexistenteDeveLancarExcecao() {
        when(tarefaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tarefaService.excluir(99L)).isInstanceOf(TarefaNaoEncontradaException.class);
        verify(tarefaRepository, never()).delete(any());
    }
}
