import { useState } from 'react';

const TITULO_MAXIMO = 100;
const DESCRICAO_MAXIMA = 500;

function TarefaForm({ onCriar }) {
  const [titulo, setTitulo] = useState('');
  const [descricao, setDescricao] = useState('');
  const [enviando, setEnviando] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setEnviando(true);
    const criada = await onCriar({ titulo, descricao });
    setEnviando(false);
    if (criada) {
      setTitulo('');
      setDescricao('');
    }
  }

  return (
    <form className="tarefa-form" onSubmit={handleSubmit}>
      <h2>Nova tarefa</h2>

      <label htmlFor="titulo">Título *</label>
      <input
        id="titulo"
        type="text"
        value={titulo}
        onChange={(event) => setTitulo(event.target.value)}
        maxLength={TITULO_MAXIMO}
        required
        placeholder="Ex.: Comprar pão"
      />

      <label htmlFor="descricao">Descrição</label>
      <textarea
        id="descricao"
        value={descricao}
        onChange={(event) => setDescricao(event.target.value)}
        maxLength={DESCRICAO_MAXIMA}
        rows={3}
        placeholder="Opcional"
      />

      <button type="submit" className="botao botao--primario" disabled={enviando}>
        {enviando ? 'Adicionando...' : 'Adicionar'}
      </button>
    </form>
  );
}

export default TarefaForm;
