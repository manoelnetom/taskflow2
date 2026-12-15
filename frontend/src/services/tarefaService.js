import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api',
});

export async function listarTarefas() {
  const response = await api.get('/tarefas');
  return response.data;
}

export async function criarTarefa(dados) {
  const response = await api.post('/tarefas', dados);
  return response.data;
}

export async function concluirTarefa(id) {
  const response = await api.patch(`/tarefas/${id}/concluir`);
  return response.data;
}

export async function excluirTarefa(id) {
  await api.delete(`/tarefas/${id}`);
}

export function extrairMensagemErro(error) {
  if (!error.response) {
    return 'Não foi possível conectar ao servidor.';
  }
  const erro = error.response.data;
  if (!erro?.mensagem) {
    return 'Ocorreu um erro inesperado.';
  }
  const detalhes = (erro.erros ?? []).map((item) => item.mensagem);
  return [erro.mensagem, ...detalhes].join(' — ');
}
