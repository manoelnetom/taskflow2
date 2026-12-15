import TarefaItem from './TarefaItem.jsx';

function TarefaLista({ tarefas, carregando, onConcluir, onExcluir }) {
  if (carregando) {
    return <p className="lista-info">Carregando tarefas...</p>;
  }

  if (tarefas.length === 0) {
    return <p className="lista-info">Nenhuma tarefa cadastrada.</p>;
  }

  return (
    <ul className="tarefa-lista">
      {tarefas.map((tarefa) => (
        <TarefaItem key={tarefa.id} tarefa={tarefa} onConcluir={onConcluir} onExcluir={onExcluir} />
      ))}
    </ul>
  );
}

export default TarefaLista;
