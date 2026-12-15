function doisDigitos(numero) {
  return String(numero).padStart(2, '0');
}

function formatarData(dataIso) {
  const data = new Date(dataIso);
  const dia = doisDigitos(data.getDate());
  const mes = doisDigitos(data.getMonth() + 1);
  const hora = doisDigitos(data.getHours());
  const minuto = doisDigitos(data.getMinutes());
  return `${dia}/${mes}/${data.getFullYear()} ${hora}:${minuto}`;
}

function TarefaItem({ tarefa, onConcluir, onExcluir }) {
  const pendente = tarefa.status === 'PENDENTE';

  return (
    <li className={`tarefa ${pendente ? 'tarefa--pendente' : 'tarefa--concluida'}`}>
      <div className="tarefa__conteudo">
        <div className="tarefa__cabecalho">
          <span className="tarefa__id">#{tarefa.id}</span>
          <span className={`status ${pendente ? 'status--pendente' : 'status--concluida'}`}>
            {pendente ? 'Pendente' : 'Concluída'}
          </span>
        </div>
        <h3 className="tarefa__titulo">{tarefa.titulo}</h3>
        {tarefa.descricao && <p className="tarefa__descricao">{tarefa.descricao}</p>}
        <small className="tarefa__data">Criada em {formatarData(tarefa.dataCriacao)}</small>
      </div>

      <div className="tarefa__acoes">
        {pendente && (
          <button type="button" className="botao botao--sucesso" onClick={() => onConcluir(tarefa.id)}>
            Concluir
          </button>
        )}
        <button type="button" className="botao botao--perigo" onClick={() => onExcluir(tarefa.id)}>
          Excluir
        </button>
      </div>
    </li>
  );
}

export default TarefaItem;
