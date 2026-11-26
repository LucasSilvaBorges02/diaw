// Camada de acesso à API REST (Spring Boot). Substitui o antigo pokedex-data.json.
const API_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080/api').replace(/\/$/, '')

async function requisicao(caminho, opcoes = {}) {
  let resposta
  try {
    resposta = await fetch(`${API_URL}${caminho}`, {
      headers: { 'Content-Type': 'application/json' },
      ...opcoes,
    })
  } catch {
    throw new Error('Não foi possível conectar à API. Verifique se o backend está rodando em ' + API_URL)
  }

  if (resposta.status === 204) return null

  const corpo = await resposta.json().catch(() => null)
  if (!resposta.ok) {
    const erro = new Error(corpo?.mensagem || `Erro ${resposta.status} ao acessar a API`)
    erro.campos = corpo?.campos || {}
    erro.status = resposta.status
    throw erro
  }
  return corpo
}

export const api = {
  listarPokemons: () => requisicao('/pokemons'),
  buscarPokemon: (id) => requisicao(`/pokemons/${id}`),
  cadastrarPokemon: (pokemon) =>
    requisicao('/pokemons', { method: 'POST', body: JSON.stringify(pokemon) }),
  atualizarPokemon: (id, pokemon) =>
    requisicao(`/pokemons/${id}`, { method: 'PUT', body: JSON.stringify(pokemon) }),
  removerPokemon: (id) => requisicao(`/pokemons/${id}`, { method: 'DELETE' }),
  listarTipos: () => requisicao('/types'),
  listarTreinadores: () => requisicao('/trainers'),
}

export { API_URL }
