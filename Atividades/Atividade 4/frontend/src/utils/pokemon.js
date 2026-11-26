// Cores associadas a cada tipo
export const CORES_TIPOS = {
  Typeless: '#68a090',
  Normal: '#a8a77a',
  Fire: '#ee8130',
  Water: '#6390f0',
  Grass: '#7ac74c',
  Electric: '#f7d02c',
  Ice: '#96d9d6',
  Fighting: '#c22e28',
  Poison: '#a33ea1',
  Ground: '#e2bf65',
  Flying: '#a98ff3',
  Psychic: '#f95587',
  Bug: '#a6b91a',
  Rock: '#b6a136',
  Ghost: '#735797',
  Dark: '#705746',
  Dragon: '#6f35fc',
  Steel: '#b7b7ce',
}

export const TIPOS_PT = {
  Typeless: 'Sem tipo',
  Normal: 'Normal',
  Fire: 'Fogo',
  Water: 'Água',
  Grass: 'Planta',
  Electric: 'Elétrico',
  Ice: 'Gelo',
  Fighting: 'Lutador',
  Poison: 'Veneno',
  Ground: 'Terra',
  Flying: 'Voador',
  Psychic: 'Psíquico',
  Bug: 'Inseto',
  Rock: 'Pedra',
  Ghost: 'Fantasma',
  Dark: 'Sombrio',
  Dragon: 'Dragão',
  Steel: 'Aço',
}

export const corDoTipo = (tipo) => CORES_TIPOS[tipo] || '#888'

export const ATRIBUTOS = [
  { chave: 'hp', rotulo: 'HP', curto: 'HP' },
  { chave: 'attack', rotulo: 'Ataque', curto: 'ATK' },
  { chave: 'defense', rotulo: 'Defesa', curto: 'DEF' },
  { chave: 'specialAttack', rotulo: 'Ataque Esp.', curto: 'SpA' },
  { chave: 'specialDefense', rotulo: 'Defesa Esp.', curto: 'SpD' },
  { chave: 'speed', rotulo: 'Velocidade', curto: 'SPE' },
]

export const VALOR_MAXIMO_ATRIBUTO = 255

export const totalDeAtributos = (pokemon) =>
  ATRIBUTOS.reduce((soma, { chave }) => soma + (Number(pokemon[chave]) || 0), 0)

export const formatarId = (id) => `#${String(id).padStart(3, '0')}`

// Imagens oficiais da PokéAPI (repositório público PokeAPI/sprites). Usadas só para os 151 Pokémon originais do script;
// Pokémon cadastrados pelo usuário recebem uma Pokébola como imagem.
export const imagemDoPokemon = (id) =>
  id >= 1 && id <= 151
    ? `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${id}.png`
    : '/pokeball.svg'
