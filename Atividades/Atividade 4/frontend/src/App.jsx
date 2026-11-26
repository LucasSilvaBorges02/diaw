import { useCallback, useEffect, useMemo, useState } from 'react'
import Header from './components/Header'
import SearchBar from './components/SearchBar'
import Filters from './components/Filters'
import PokemonList from './components/PokemonList'
import PokemonDetails from './components/PokemonDetails'
import PokemonForm from './components/PokemonForm'
import ConfirmDialog from './components/ConfirmDialog'
import TrainerList from './components/TrainerList'
import Toast from './components/Toast'
import { usePokedex } from './hooks/usePokedex'
import { totalDeAtributos } from './utils/pokemon'
import { API_URL } from './services/api'
import './css/App.css'

function lerTemaSalvo() {
  try {
    return localStorage.getItem('pokedex-tema') || 'escuro'
  } catch {
    return 'escuro'
  }
}

function App() {
  const { pokemons, tipos, treinadores, carregando, erro, carregar, cadastrar, atualizar, remover } = usePokedex()

  const [aba, setAba] = useState('pokedex')
  const [tema, setTema] = useState(lerTemaSalvo)
  const [busca, setBusca] = useState('')
  const [tipoSelecionado, setTipoSelecionado] = useState('')
  const [ordenacao, setOrdenacao] = useState('id')
  const [idSelecionado, setIdSelecionado] = useState(null)
  const [formulario, setFormulario] = useState(null) // { pokemon: null | Pokemon }
  const [paraExcluir, setParaExcluir] = useState(null)
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    document.documentElement.dataset.tema = tema
    try {
      localStorage.setItem('pokedex-tema', tema)
    } catch {
      /* armazenamento indisponível: o tema só não fica salvo */
    }
  }, [tema])

  // Tipos que realmente aparecem nos Pokémon (na ordem da coleção "types")
  const tiposUsados = useMemo(() => {
    const presentes = new Set(pokemons.flatMap((p) => p.types))
    return tipos.map((t) => t.name).filter((nome) => presentes.has(nome))
  }, [pokemons, tipos])

  const todosOsTipos = useMemo(
    () => tipos.map((t) => t.name).filter((nome) => nome !== 'Typeless'),
    [tipos],
  )

  // Estado derivado: lista filtrada e ordenada
  const pokemonsFiltrados = useMemo(() => {
    const termo = busca.trim().toLowerCase().replace(/^#/, '')
    const numero = /^\d+$/.test(termo) ? Number(termo) : null

    const filtrados = pokemons.filter((p) => {
      const combinaBusca =
        !termo || p.name.toLowerCase().includes(termo) || (numero !== null && p.id === numero)
      const combinaTipo = !tipoSelecionado || p.types.includes(tipoSelecionado)
      return combinaBusca && combinaTipo
    })

    return [...filtrados].sort((a, b) => {
      if (ordenacao === 'id') return a.id - b.id
      if (ordenacao === 'name') return a.name.localeCompare(b.name)
      if (ordenacao === 'total') return totalDeAtributos(b) - totalDeAtributos(a)
      return b[ordenacao] - a[ordenacao]
    })
  }, [pokemons, busca, tipoSelecionado, ordenacao])

  const selecionado = pokemons.find((p) => p.id === idSelecionado) || null

  const navegar = (passo) => {
    const lista = pokemonsFiltrados.some((p) => p.id === idSelecionado) ? pokemonsFiltrados : pokemons
    const indice = lista.findIndex((p) => p.id === idSelecionado)
    if (indice === -1 || lista.length === 0) return
    setIdSelecionado(lista[(indice + passo + lista.length) % lista.length].id)
  }

  const sortear = () => {
    const lista = pokemonsFiltrados.length ? pokemonsFiltrados : pokemons
    if (lista.length) setIdSelecionado(lista[Math.floor(Math.random() * lista.length)].id)
  }

  const salvar = async (dados) => {
    if (formulario.pokemon) {
      const atualizado = await atualizar(formulario.pokemon.id, dados)
      setAviso(`✅ ${atualizado.name} atualizado!`)
      setIdSelecionado(atualizado.id)
    } else {
      const novo = await cadastrar(dados)
      setAviso(`✅ ${novo.name} cadastrado com o número #${novo.id}!`)
      setIdSelecionado(novo.id)
    }
    setFormulario(null)
  }

  const excluir = async (pokemon) => {
    try {
      await remover(pokemon.id)
      setAviso(`🗑️ ${pokemon.name} foi excluído.`)
    } catch (e) {
      setAviso(`⚠️ ${e.message}`)
    } finally {
      setParaExcluir(null)
    }
  }

  const fecharAviso = useCallback(() => setAviso(''), [])
  const fecharDetalhes = useCallback(() => setIdSelecionado(null), [])
  const fecharFormulario = useCallback(() => setFormulario(null), [])
  const fecharConfirmacao = useCallback(() => setParaExcluir(null), [])

  return (
    <div className="app">
      <Header
        abaAtiva={aba}
        onTrocarAba={setAba}
        tema={tema}
        onTrocarTema={() => setTema((t) => (t === 'escuro' ? 'claro' : 'escuro'))}
        totalPokemons={pokemons.length}
      />

      <main className="conteudo">
        {carregando && (
          <div className="estado-carregando">
            <img src="/pokeball.svg" alt="" className="girando" />
            <p>Carregando Pokémon da API...</p>
          </div>
        )}

        {!carregando && erro && (
          <div className="estado-erro">
            <h2>😵 Ops! Não foi possível carregar a Pokédex</h2>
            <p>{erro}</p>
            <p className="estado-erro__dica">API configurada: <code>{API_URL}</code></p>
            <button className="botao botao--primario" onClick={carregar}>Tentar novamente</button>
          </div>
        )}

        {!carregando && !erro && aba === 'pokedex' && (
          <>
            <SearchBar valor={busca} onChange={setBusca} />
            <Filters
              tipos={tiposUsados}
              tipoSelecionado={tipoSelecionado}
              onSelecionarTipo={setTipoSelecionado}
              ordenacao={ordenacao}
              onOrdenar={setOrdenacao}
              onAleatorio={sortear}
              onNovo={() => setFormulario({ pokemon: null })}
            />
            <p className="contador">
              {pokemonsFiltrados.length} de {pokemons.length} Pokémon
            </p>
            <PokemonList pokemons={pokemonsFiltrados} onSelecionar={(p) => setIdSelecionado(p.id)} />
          </>
        )}

        {!carregando && !erro && aba === 'treinadores' && (
          <TrainerList treinadores={treinadores} onSelecionarPokemon={(p) => setIdSelecionado(p.id)} />
        )}
      </main>

      <footer className="rodape">
        React + Vite → Spring Boot → MongoDB · DIAW · PUC Minas
      </footer>

      {selecionado && (
        <PokemonDetails
          pokemon={selecionado}
          treinadores={treinadores}
          onFechar={fecharDetalhes}
          onEditar={(p) => {
            setIdSelecionado(null)
            setFormulario({ pokemon: p })
          }}
          onExcluir={(p) => {
            setIdSelecionado(null)
            setParaExcluir(p)
          }}
          onAnterior={() => navegar(-1)}
          onProximo={() => navegar(1)}
        />
      )}

      {formulario && (
        <PokemonForm
          key={formulario.pokemon?.id ?? 'novo'}
          pokemon={formulario.pokemon}
          tipos={todosOsTipos}
          onSalvar={salvar}
          onFechar={fecharFormulario}
        />
      )}

      <ConfirmDialog pokemon={paraExcluir} onConfirmar={excluir} onCancelar={fecharConfirmacao} />
      <Toast mensagem={aviso} onFechar={fecharAviso} />
    </div>
  )
}

export default App
