import { useState } from 'react'
import Modal from './Modal'
import { ATRIBUTOS, corDoTipo, TIPOS_PT } from '../utils/pokemon'
import '../css/PokemonForm.css'

const VAZIO = {
  id: '',
  name: '',
  hp: 50,
  attack: 50,
  defense: 50,
  specialAttack: 50,
  specialDefense: 50,
  speed: 50,
  types: [],
}

/** Formulário de cadastro (POST) e edição (PUT) de Pokémon. */
function PokemonForm({ pokemon, tipos, onSalvar, onFechar }) {
  const editando = Boolean(pokemon)
  const [dados, setDados] = useState(() => (pokemon ? { ...pokemon } : { ...VAZIO }))
  const [erros, setErros] = useState({})
  const [mensagem, setMensagem] = useState('')
  const [salvando, setSalvando] = useState(false)

  const alterar = (campo, valor) => {
    setDados((d) => ({ ...d, [campo]: valor }))
    setErros((e) => ({ ...e, [campo]: undefined }))
  }

  const alternarTipo = (tipo) => {
    setErros((e) => ({ ...e, types: undefined }))
    setDados((d) => {
      if (d.types.includes(tipo)) return { ...d, types: d.types.filter((t) => t !== tipo) }
      if (d.types.length >= 2) return d // no máximo 2 tipos
      return { ...d, types: [...d.types, tipo] }
    })
  }

  const validar = () => {
    const novosErros = {}
    if (!dados.name.trim()) novosErros.name = 'Informe o nome'
    if (!editando && dados.id !== '' && Number(dados.id) < 1) novosErros.id = 'O número deve ser maior que zero'
    ATRIBUTOS.forEach(({ chave, rotulo }) => {
      const valor = Number(dados[chave])
      if (!Number.isInteger(valor) || valor < 1 || valor > 255) novosErros[chave] = `${rotulo}: de 1 a 255`
    })
    if (dados.types.length === 0) novosErros.types = 'Escolha pelo menos um tipo'
    setErros(novosErros)
    return Object.keys(novosErros).length === 0
  }

  const enviar = async (e) => {
    e.preventDefault()
    setMensagem('')
    if (!validar()) return

    const corpo = {
      name: dados.name.trim(),
      types: dados.types,
      ...Object.fromEntries(ATRIBUTOS.map(({ chave }) => [chave, Number(dados[chave])])),
    }
    if (!editando && dados.id !== '') corpo.id = Number(dados.id)

    setSalvando(true)
    try {
      await onSalvar(corpo)
    } catch (erro) {
      setMensagem(erro.message)
      setErros(erro.campos || {})
    } finally {
      setSalvando(false)
    }
  }

  return (
    <Modal aberto onFechar={onFechar} largura={620} rotulo={editando ? 'Editar Pokémon' : 'Novo Pokémon'}>
      <form className="pokemon-form" onSubmit={enviar} noValidate>
        <h2>{editando ? `✏️ Editar ${pokemon.name}` : '➕ Novo Pokémon'}</h2>

        <div className="pokemon-form__linha">
          <label className="campo campo--id">
            Número
            <input
              type="number"
              min="1"
              value={dados.id}
              disabled={editando}
              placeholder="Automático"
              onChange={(e) => alterar('id', e.target.value)}
            />
            {erros.id && <small className="campo__erro">{erros.id}</small>}
          </label>
          <label className="campo">
            Nome
            <input
              type="text"
              maxLength={30}
              value={dados.name}
              onChange={(e) => alterar('name', e.target.value)}
              placeholder="Ex.: Pikachu"
              autoFocus
            />
            {erros.name && <small className="campo__erro">{erros.name}</small>}
          </label>
        </div>

        <fieldset className="pokemon-form__tipos">
          <legend>Tipos (até 2)</legend>
          {tipos.map((tipo) => (
            <button
              type="button"
              key={tipo}
              className={`chip ${dados.types.includes(tipo) ? 'chip--ativo' : ''}`}
              style={{ '--cor-tipo': corDoTipo(tipo) }}
              onClick={() => alternarTipo(tipo)}
            >
              {TIPOS_PT[tipo] || tipo}
            </button>
          ))}
          {erros.types && <small className="campo__erro">{erros.types}</small>}
        </fieldset>

        <div className="pokemon-form__atributos">
          {ATRIBUTOS.map(({ chave, rotulo }) => (
            <label key={chave} className="campo">
              {rotulo}
              <input
                type="number"
                min="1"
                max="255"
                value={dados[chave]}
                onChange={(e) => alterar(chave, e.target.value)}
              />
              {erros[chave] && <small className="campo__erro">{erros[chave]}</small>}
            </label>
          ))}
        </div>

        {mensagem && <p className="pokemon-form__mensagem">⚠️ {mensagem}</p>}

        <div className="pokemon-form__acoes">
          <button type="button" className="botao botao--secundario" onClick={onFechar}>Cancelar</button>
          <button type="submit" className="botao botao--primario" disabled={salvando}>
            {salvando ? 'Salvando...' : editando ? 'Salvar alterações' : 'Cadastrar'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

export default PokemonForm
