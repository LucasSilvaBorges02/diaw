import Modal from './Modal'
import TypeBadge from './TypeBadge'
import StatBar from './StatBar'
import PokemonImage from './PokemonImage'
import { ATRIBUTOS, corDoTipo, formatarId, totalDeAtributos } from '../utils/pokemon'
import '../css/PokemonDetails.css'

function PokemonDetails({ pokemon, treinadores, onFechar, onEditar, onExcluir, onAnterior, onProximo }) {
  if (!pokemon) return null

  const cor = corDoTipo(pokemon.types[0])
  const donos = treinadores.filter((t) => t.pokemons.some((p) => p.id === pokemon.id))

  return (
    <Modal aberto onFechar={onFechar} largura={760} rotulo={`Detalhes de ${pokemon.name}`}>
      <div className="details" style={{ '--cor-tipo': cor }}>
        <div className="details__topo">
          <button className="details__navegar" onClick={onAnterior} aria-label="Pokémon anterior">‹</button>
          <PokemonImage key={pokemon.id} pokemon={pokemon} className="details__imagem" />
          <button className="details__navegar" onClick={onProximo} aria-label="Próximo Pokémon">›</button>
        </div>

        <div className="details__corpo">
          <span className="details__id">{formatarId(pokemon.id)}</span>
          <h2 className="details__nome">{pokemon.name}</h2>
          <div className="details__tipos">
            {pokemon.types.map((tipo) => <TypeBadge key={tipo} tipo={tipo} />)}
          </div>

          <h3>Atributos base</h3>
          <div className="details__atributos">
            {ATRIBUTOS.map(({ chave, rotulo }) => (
              <StatBar key={chave} rotulo={rotulo} valor={pokemon[chave]} />
            ))}
            <div className="details__total">
              <span>Total</span>
              <strong>{totalDeAtributos(pokemon)}</strong>
            </div>
          </div>

          {donos.length > 0 && (
            <>
              <h3>Treinadores</h3>
              <ul className="details__donos">
                {donos.map((t) => (
                  <li key={t.id}>🧑‍🚀 {t.name} <small>🏅 {t.badges}</small></li>
                ))}
              </ul>
            </>
          )}

          <div className="details__acoes">
            <button className="botao botao--secundario" onClick={() => onEditar(pokemon)}>✏️ Editar</button>
            <button className="botao botao--perigo" onClick={() => onExcluir(pokemon)}>🗑️ Excluir</button>
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default PokemonDetails
