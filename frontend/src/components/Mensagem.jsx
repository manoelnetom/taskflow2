function Mensagem({ tipo, texto, onFechar }) {
  if (!texto) {
    return null;
  }

  return (
    <div className={`mensagem mensagem--${tipo}`} role={tipo === 'erro' ? 'alert' : 'status'}>
      <span>{texto}</span>
      <button type="button" className="mensagem__fechar" onClick={onFechar} aria-label="Fechar mensagem">
        ×
      </button>
    </div>
  );
}

export default Mensagem;
