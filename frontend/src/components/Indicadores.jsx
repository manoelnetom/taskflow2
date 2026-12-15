function Indicadores({ tarefas }) {
  const total = tarefas.length;
  const pendentes = tarefas.filter((tarefa) => tarefa.status === 'PENDENTE').length;
  const concluidas = tarefas.filter((tarefa) => tarefa.status === 'CONCLUIDA').length;

  return (
    <section className="indicadores" aria-label="Indicadores">
      <div className="indicador">
        <span className="indicador__valor">{total}</span>
        <span className="indicador__rotulo">Total</span>
      </div>
      <div className="indicador indicador--pendente">
        <span className="indicador__valor">{pendentes}</span>
        <span className="indicador__rotulo">Pendentes</span>
      </div>
      <div className="indicador indicador--concluida">
        <span className="indicador__valor">{concluidas}</span>
        <span className="indicador__rotulo">Concluídas</span>
      </div>
    </section>
  );
}

export default Indicadores;
