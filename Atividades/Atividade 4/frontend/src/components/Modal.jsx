import { useEffect } from 'react'
import '../css/Modal.css'

function Modal({ aberto, onFechar, children, largura = 640, rotulo }) {
  useEffect(() => {
    if (!aberto) return
    const aoPressionar = (e) => e.key === 'Escape' && onFechar()
    document.addEventListener('keydown', aoPressionar)
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', aoPressionar)
      document.body.style.overflow = ''
    }
  }, [aberto, onFechar])

  if (!aberto) return null

  return (
    <div className="modal__fundo" onMouseDown={onFechar}>
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-label={rotulo}
        style={{ maxWidth: largura }}
        onMouseDown={(e) => e.stopPropagation()}
      >
        <button className="modal__fechar" onClick={onFechar} aria-label="Fechar">✕</button>
        {children}
      </div>
    </div>
  )
}

export default Modal
