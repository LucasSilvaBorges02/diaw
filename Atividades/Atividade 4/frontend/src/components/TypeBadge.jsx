import { corDoTipo, TIPOS_PT } from '../utils/pokemon'
import '../css/TypeBadge.css'

function TypeBadge({ tipo, pequeno = false }) {
  return (
    <span
      className={`type-badge ${pequeno ? 'type-badge--pequeno' : ''}`}
      style={{ '--cor-tipo': corDoTipo(tipo) }}
      title={tipo}
    >
      {TIPOS_PT[tipo] || tipo}
    </span>
  )
}

export default TypeBadge
