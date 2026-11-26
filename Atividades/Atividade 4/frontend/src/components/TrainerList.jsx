import PokemonImage from './PokemonImage'
import { formatarId } from '../utils/pokemon'
import '../css/TrainerList.css'

function TrainerList({ treinadores, onSelecionarPokemon }) {
  return (
    <section className="trainer-list">
      {treinadores.map((treinador) => (
        <article key={treinador.id} className="trainer-card">
          <header>
            <h3>🧑‍🚀 {treinador.name}</h3>
            <span className="trainer-card__insignias" title="Insígnias">🏅 {treinador.badges}</span>
          </header>
          {treinador.pokemons.length === 0 ? (
            <p className="trainer-card__vazio">Nenhum Pokémon na equipe.</p>
          ) : (
            <ul>
              {treinador.pokemons.map((pokemon, indice) => (
                <li key={`${pokemon.id}-${indice}`}>
                  <button onClick={() => onSelecionarPokemon(pokemon)} title={pokemon.name}>
                    <PokemonImage pokemon={pokemon} />
                    <span>{pokemon.name}</span>
                    <small>{formatarId(pokemon.id)}</small>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </article>
      ))}
    </section>
  )
}

export default TrainerList
