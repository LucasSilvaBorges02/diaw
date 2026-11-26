import { useState } from 'react'
import { imagemDoPokemon } from '../utils/pokemon'

/** Imagem do Pokémon com fallback para a Pokébola caso a imagem externa falhe. */
function PokemonImage({ pokemon, className }) {
  const [falhou, setFalhou] = useState(false)
  const src = falhou ? '/pokeball.svg' : imagemDoPokemon(pokemon.id)

  return (
    <img
      key={pokemon.id}
      className={className}
      src={src}
      alt={pokemon.name}
      loading="lazy"
      onError={() => setFalhou(true)}
    />
  )
}

export default PokemonImage
