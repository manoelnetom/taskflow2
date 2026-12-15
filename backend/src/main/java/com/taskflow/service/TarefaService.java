package com.taskflow.service;

import com.taskflow.dto.TarefaRequest;
import com.taskflow.dto.TarefaResponse;
import com.taskflow.entity.Tarefa;
import com.taskflow.exception.TarefaJaConcluidaException;
import com.taskflow.exception.TarefaNaoEncontradaException;
import com.taskflow.repository.TarefaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;

    public TarefaService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional
    public TarefaResponse criar(TarefaRequest request) {
        Tarefa tarefa = new Tarefa(request.titulo(), request.descricao());
        return TarefaResponse.de(tarefaRepository.save(tarefa));
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listar() {
        return tarefaRepository.findAllByOrderByDataCriacaoDescIdDesc().stream()
                .map(TarefaResponse::de)
                .toList();
    }

    @Transactional
    public TarefaResponse concluir(Long id) {
        Tarefa tarefa = buscarPorId(id);
        if (tarefa.isConcluida()) {
            throw new TarefaJaConcluidaException();
        }
        tarefa.concluir();
        return TarefaResponse.de(tarefaRepository.save(tarefa));
    }

    @Transactional
    public void excluir(Long id) {
        tarefaRepository.delete(buscarPorId(id));
    }

    private Tarefa buscarPorId(Long id) {
        return tarefaRepository.findById(id)
                .orElseThrow(TarefaNaoEncontradaException::new);
    }
}
