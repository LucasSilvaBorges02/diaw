import { createContext, useContext, useState } from 'react'
import { api } from '../services/api'

const AuthContext = createContext(null)

function usuarioSalvo() {
  try {
    return JSON.parse(localStorage.getItem('usuario') ?? 'null')
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(usuarioSalvo)

  async function entrar(login, senha) {
    const { token, usuario } = await api('/api/auth/login', { metodo: 'POST', corpo: { login, senha } })
    try {
      localStorage.setItem('token', token)
      localStorage.setItem('usuario', JSON.stringify(usuario))
    } catch { /* sem armazenamento: o login vale só nesta aba */ }
    setUsuario(usuario)
    return usuario
  }

  function sair() {
    try { localStorage.clear() } catch { /* ignora */ }
    setUsuario(null)
  }

  return <AuthContext.Provider value={{ usuario, entrar, sair }}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => useContext(AuthContext)
