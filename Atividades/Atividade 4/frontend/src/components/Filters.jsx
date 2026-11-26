import { corDoTipo, TIPOS_PT } from '../utils/pokemon'
import '../css/Filters.css'

const ORDENACOES = [
  { valor: 'id', rotulo: 'Número' },
  { valor: 'name', rotulo: 'Nome' },
  { valor: 'hp', rotulo: 'HP' },
  { valor: 'attack', rotulo: 'Ataque' },
  { valor: 'defense', rotulo: 'Defesa' },
  { valor: 'specialAttack', rotulo: 'Ataque Esp.' },
  { valor: 'specialDefense', rotulo: 'Defesa Esp.' },
  { valor: 'speed', rotulo: 'Velocidade' },
  { valor: 'total', rotulo: 'Total' },
]

function Filters({ tipos, tipoSelecionado, onSelecionarTipo, ordenacao, onOrdenar, onAleatorio, onNovo }) {
  return (
    <div className="filters">
      <div className="filters__tipos" role="group" aria-label="Filtrar por tipo">
        <button
          className={`chip ${tipoSelecionado === '' ? 'chip--ativo' : ''}`}
          onClick={() => onSelecionarTipo('')}
        >
          Todos
        </button>
        {tipos.map((tipo) => (
          <button
            key={tipo}
            className={`chip ${tipoSelecionado === tipo ? 'chip--ativo' : ''}`}
            style={{ '--cor-tipo': corDoTipo(tipo) }}
            onClick={() => onSelecionarTipo(tipoSelecionado === tipo ? '' : tipo)}
          >
            {TIPOS_PT[tipo] || tipo}
          </button>
        ))}
      </div>

      <div className="filters__acoes">
        <label className="filters__ordenar">
          Ordenar por
          <select value={ordenacao} onChange={(e) => onOrdenar(e.target.value)}>
            {ORDENACOES.map((o) => (
              <option key={o.valor} value={o.valor}>{o.rotulo}</option>
            ))}
          </select>
        </label>
        <button className="botao botao--secundario" onClick={onAleatorio}>🎲 Aleatório</button>
        <button className="botao botao--primario" onClick={onNovo}>➕ Novo Pokémon</button>
      </div>
    </div>
  )
}

export default Filters
