import { useCallback, useEffect, useState } from 'react';
import Indicadores from '../components/Indicadores.jsx';
import Mensagem from '../components/Mensagem.jsx';
import TarefaForm from '../components/TarefaForm.jsx';
import TarefaLista from '../components/TarefaLista.jsx';
import {
  concluirTarefa,
  criarTarefa,
  excluirTarefa,
  extrairMensagemErro,
  listarTarefas,
} from '../services/tarefaService.js';

const DURACAO_MENSAGEM_MS = 4000;

function PaginaPrincipal() {
  const [tarefas, setTarefas] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [mensagem, setMensagem] = useState(null);

  const exibirSucesso = (texto) => setMensagem({ tipo: 'sucesso', texto });
  const exibirErro = (error) => setMensagem({ tipo: 'erro', texto: extrairMensagemErro(error) });

  const carregarTarefas = useCallback(async () => {
    try {
      setTarefas(await listarTarefas());
    } catch (error) {
      exibirErro(error);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregarTarefas();
  }, [carregarTarefas]);

  useEffect(() => {
    if (!mensagem) {
      return undefined;
    }
    const temporizador = setTimeout(() => setMensagem(null), DURACAO_MENSAGEM_MS);
    return () => clearTimeout(temporizador);
  }, [mensagem]);

  async function handleCriar(dados) {
    try {
      await criarTarefa(dados);
      exibirSucesso('Tarefa cadastrada com sucesso.');
      await carregarTarefas();
      return true;
    } catch (error) {
      exibirErro(error);
      return false;
    }
  }

  async function handleConcluir(id) {
    try {
      await concluirTarefa(id);
      exibirSucesso('Tarefa concluída com sucesso.');
    } catch (error) {
      exibirErro(error);
    }
    await carregarTarefas();
  }

  async function handleExcluir(id) {
    if (!window.confirm('Deseja excluir esta tarefa?')) {
      return;
    }
    try {
      await excluirTarefa(id);
      exibirSucesso('Tarefa excluída com sucesso.');
    } catch (error) {
      exibirErro(error);
    }
    await carregarTarefas();
  }

  return (
    <main className="container">
      <header className="cabecalho">
        <h1>TaskFlow</h1>
        <p>Gerenciamento simples de tarefas</p>
      </header>

      <Mensagem tipo={mensagem?.tipo} texto={mensagem?.texto} onFechar={() => setMensagem(null)} />

      <Indicadores tarefas={tarefas} />

      <TarefaForm onCriar={handleCriar} />

      <section>
        <h2>Tarefas</h2>
        <TarefaLista
          tarefas={tarefas}
          carregando={carregando}
          onConcluir={handleConcluir}
          onExcluir={handleExcluir}
        />
      </section>
    </main>
  );
}

export default PaginaPrincipal;
