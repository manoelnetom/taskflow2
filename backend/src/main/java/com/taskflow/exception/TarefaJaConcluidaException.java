package com.taskflow.exception;

public class TarefaJaConcluidaException extends RuntimeException {

    public TarefaJaConcluidaException() {
        super("Tarefa já está concluída");
    }
}
