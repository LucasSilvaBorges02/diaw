// Comunicação com a API Spring Boot. O token JWT do login vai no cabeçalho Authorization.
const API_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '')

function ler(chave) {
  try {
    return localStorage.getItem(chave)
  } catch {
    return null
  }
}

export async function api(caminho, { metodo = 'GET', corpo } = {}) {
  const token = ler('token')
  let resposta
  try {
    resposta = await fetch(`${API_URL}${caminho}`, {
      method: metodo,
      headers: {
        ...(corpo ? { 'Content-Type': 'application/json' } : {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: corpo ? JSON.stringify(corpo) : undefined,
    })
  } catch {
    throw new Error(`Não foi possível conectar à API (${API_URL}). O backend está rodando?`)
  }

  if (resposta.status === 401 && token) {
    try { localStorage.clear() } catch { /* ignora */ }
    window.location.href = '/login'
  }
  if (resposta.status === 204) return null

  const dados = await resposta.json().catch(() => null)
  if (!resposta.ok) {
    const erro = new Error(dados?.erro ?? `Erro ${resposta.status}`)
    erro.campos = dados?.campos ?? {}
    throw erro
  }
  return dados
}

export { API_URL }
