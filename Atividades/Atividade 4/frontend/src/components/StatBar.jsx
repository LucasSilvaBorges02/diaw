import { VALOR_MAXIMO_ATRIBUTO } from '../utils/pokemon'
import '../css/StatBar.css'

function StatBar({ rotulo, valor, cor }) {
  const porcentagem = Math.min(100, (valor / VALOR_MAXIMO_ATRIBUTO) * 100)
  const nivel = valor >= 100 ? 'alto' : valor >= 60 ? 'medio' : 'baixo'

  return (
    <div className="stat-bar">
      <span className="stat-bar__rotulo">{rotulo}</span>
      <span className="stat-bar__valor">{valor}</span>
      <div className="stat-bar__trilho">
        <div
          className={`stat-bar__preenchimento stat-bar__preenchimento--${nivel}`}
          style={{ width: `${porcentagem}%`, ...(cor ? { background: cor } : {}) }}
        />
      </div>
    </div>
  )
}

export default StatBar
