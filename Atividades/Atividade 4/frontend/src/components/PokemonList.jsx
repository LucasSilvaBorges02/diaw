import PokemonCard from './PokemonCard'
import '../css/PokemonList.css'

function PokemonList({ pokemons, onSelecionar }) {
  if (pokemons.length === 0) {
    return (
      <div className="estado-vazio">
        <img src="/pokeball.svg" alt="" />
        <h2>Nenhum Pokémon encontrado</h2>
        <p>Tente outro nome, número ou tipo.</p>
      </div>
    )
  }

  return (
    <section className="pokemon-list">
      {pokemons.map((pokemon) => (
        <PokemonCard key={pokemon.id} pokemon={pokemon} onSelecionar={onSelecionar} />
      ))}
    </section>
  )
}

export default PokemonList
