import { useCallback, useEffect, useState } from 'react'
import { api } from '../services/api'

/** Carrega Pokémon, tipos e treinadores da API e expõe as operações de CRUD. */
export function usePokedex() {
  const [pokemons, setPokemons] = useState([])
  const [tipos, setTipos] = useState([])
  const [treinadores, setTreinadores] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState(null)

  const carregar = useCallback(async () => {
    setCarregando(true)
    setErro(null)
    try {
      const [listaPokemons, listaTipos, listaTreinadores] = await Promise.all([
        api.listarPokemons(),
        api.listarTipos(),
        api.listarTreinadores(),
      ])
      setPokemons(listaPokemons)
      setTipos(listaTipos)
      setTreinadores(listaTreinadores)
    } catch (e) {
      setErro(e.message)
    } finally {
      setCarregando(false)
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  const recarregarTreinadores = async () => {
    try {
      setTreinadores(await api.listarTreinadores())
    } catch {
      /* a lista de treinadores é secundária; mantém a anterior */
    }
  }

  const cadastrar = async (dados) => {
    const novo = await api.cadastrarPokemon(dados)
    setPokemons((lista) => [...lista, novo].sort((a, b) => a.id - b.id))
    return novo
  }

  const atualizar = async (id, dados) => {
    const atualizado = await api.atualizarPokemon(id, dados)
    setPokemons((lista) => lista.map((p) => (p.id === id ? atualizado : p)))
    recarregarTreinadores()
    return atualizado
  }

  const remover = async (id) => {
    await api.removerPokemon(id)
    setPokemons((lista) => lista.filter((p) => p.id !== id))
    recarregarTreinadores()
  }

  return { pokemons, tipos, treinadores, carregando, erro, carregar, cadastrar, atualizar, remover }
}
