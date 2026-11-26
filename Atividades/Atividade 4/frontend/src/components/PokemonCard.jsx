import TypeBadge from './TypeBadge'
import PokemonImage from './PokemonImage'
import { ATRIBUTOS, corDoTipo, formatarId } from '../utils/pokemon'
import '../css/PokemonCard.css'

function PokemonCard({ pokemon, onSelecionar }) {
  const corPrincipal = corDoTipo(pokemon.types[0])

  return (
    <button
      className="pokemon-card"
      style={{ '--cor-tipo': corPrincipal }}
      onClick={() => onSelecionar(pokemon)}
      aria-label={`Ver detalhes de ${pokemon.name}`}
    >
      <span className="pokemon-card__id">{formatarId(pokemon.id)}</span>
      <div className="pokemon-card__imagem">
        <PokemonImage pokemon={pokemon} />
      </div>
      <h3 className="pokemon-card__nome">{pokemon.name}</h3>
      <div className="pokemon-card__tipos">
        {pokemon.types.map((tipo) => (
          <TypeBadge key={tipo} tipo={tipo} pequeno />
        ))}
      </div>
      <dl className="pokemon-card__atributos">
        {ATRIBUTOS.map(({ chave, curto }) => (
          <div key={chave}>
            <dt>{curto}</dt>
            <dd>{pokemon[chave]}</dd>
          </div>
        ))}
      </dl>
    </button>
  )
}

export default PokemonCard
