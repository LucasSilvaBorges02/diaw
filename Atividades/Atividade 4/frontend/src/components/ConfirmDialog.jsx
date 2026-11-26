import { useState } from 'react'
import Modal from './Modal'

function ConfirmDialog({ pokemon, onConfirmar, onCancelar }) {
  const [excluindo, setExcluindo] = useState(false)
  if (!pokemon) return null

  const confirmar = async () => {
    setExcluindo(true)
    try {
      await onConfirmar(pokemon)
    } finally {
      setExcluindo(false)
    }
  }

  return (
    <Modal aberto onFechar={onCancelar} largura={420} rotulo="Confirmar exclusão">
      <div className="confirmar">
        <h2>🗑️ Excluir {pokemon.name}?</h2>
        <p>Essa ação remove o Pokémon do MongoDB e das equipes dos treinadores.</p>
        <div className="pokemon-form__acoes">
          <button className="botao botao--secundario" onClick={onCancelar}>Cancelar</button>
          <button className="botao botao--perigo" onClick={confirmar} disabled={excluindo}>
            {excluindo ? 'Excluindo...' : 'Excluir'}
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default ConfirmDialog
