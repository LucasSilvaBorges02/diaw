import { useEffect } from 'react'
import { STATUS_DISCIPLINA, STATUS_MATRICULA } from '../utils/formato'

export function Aviso({ tipo = 'erro', children, onFechar }) {
  if (!children) return null
  return (
    <div className={`aviso aviso-${tipo}`} role={tipo === 'erro' ? 'alert' : 'status'}>
      <span>{children}</span>
      {onFechar && <button onClick={onFechar} aria-label="Fechar aviso">✕</button>}
    </div>
  )
}

export function Etiqueta({ status }) {
  const texto = STATUS_DISCIPLINA[status] ?? STATUS_MATRICULA[status] ?? status
  return <span className={`etiqueta ${status?.toLowerCase()}`}>{texto}</span>
}

export function Vagas({ inscritos, vagas }) {
  const total = inscritos + vagas
  const pct = total ? Math.round((inscritos / total) * 100) : 0
  return (
    <div className="vagas" title={`${inscritos} de ${total} vagas preenchidas`}>
      <div className="barra"><div style={{ width: `${pct}%` }} className={pct >= 100 ? 'cheia' : ''} /></div>
      <small>{inscritos}/{total}</small>
    </div>
  )
}

export function Modal({ titulo, onFechar, children, largura = 560 }) {
  useEffect(() => {
    const tecla = (e) => e.key === 'Escape' && onFechar()
    document.addEventListener('keydown', tecla)
    return () => document.removeEventListener('keydown', tecla)
  }, [onFechar])

  return (
    <div className="modal-fundo" onMouseDown={onFechar}>
      <div className="modal" style={{ maxWidth: largura }} role="dialog" aria-modal="true" aria-label={titulo}
        onMouseDown={(e) => e.stopPropagation()}>
        <header>
          <h2>{titulo}</h2>
          <button className="fechar" onClick={onFechar} aria-label="Fechar">✕</button>
        </header>
        {children}
      </div>
    </div>
  )
}

export function Carregando({ texto = 'Carregando...' }) {
  return <p className="carregando"><span className="spinner" /> {texto}</p>
}

export function Vazio({ children }) {
  return <p className="vazio">{children}</p>
}

/** Campo de formulário com rótulo e mensagem de erro vinda da API. */
export function Campo({ rotulo, erro, children, inteiro }) {
  return (
    <label className={inteiro ? 'inteiro' : ''}>
      {rotulo}
      {children}
      {erro && <small className="erro-campo">{erro}</small>}
    </label>
  )
}
