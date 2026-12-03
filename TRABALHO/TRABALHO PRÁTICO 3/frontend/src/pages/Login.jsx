import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { inicioPorPerfil } from '../utils/formato'
import { Aviso } from '../components/Ui'

const DEMO = [
  ['secretaria', 'Secretaria'],
  ['professor', 'Professor'],
  ['aluno', 'Aluno'],
]

export default function Login() {
  const { usuario, entrar } = useAuth()
  const navegar = useNavigate()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [entrando, setEntrando] = useState(false)

  if (usuario) return <Navigate to={inicioPorPerfil[usuario.perfil]} replace />

  async function enviar(e) {
    e.preventDefault()
    setErro('')
    setEntrando(true)
    try {
      const logado = await entrar(login.trim(), senha)
      navegar(inicioPorPerfil[logado.perfil])
    } catch (erro) {
      setErro(erro.message)
    } finally {
      setEntrando(false)
    }
  }

  return (
    <div className="tela-login">
      <aside className="apresentacao">
        <div className="marca grande"><img src="/logo.svg" alt="" /><span>Matrícula<b>Fácil</b></span></div>
        <h2>Sistema de Matrículas da Universidade</h2>
        <ul>
          <li>Alunos se matriculam em até <b>4 obrigatórias</b> e <b>2 optativas</b>.</li>
          <li>Disciplinas com menos de <b>3 alunos</b> são canceladas ao fim do período.</li>
          <li>Cada turma comporta até <b>60 alunos</b>.</li>
          <li>O sistema de cobranças é avisado a cada matrícula.</li>
        </ul>
      </aside>
      <main className="painel-login">
        <form className="form cartao" onSubmit={enviar}>
          <h1>Entrar</h1>
          <p className="sub">Use o login e a senha fornecidos pela secretaria.</p>
          <label>
            Login
            <input value={login} onChange={(e) => setLogin(e.target.value)} autoComplete="username" autoFocus required />
          </label>
          <label>
            Senha
            <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} autoComplete="current-password" required />
          </label>
          <Aviso>{erro}</Aviso>
          <button className="btn largo" disabled={entrando}>{entrando ? 'Entrando...' : 'Entrar'}</button>
          <div className="dica">
            <p>Usuários de demonstração (senha <code>123456</code>):</p>
            <div className="acoes">
              {DEMO.map(([l, rotulo]) => (
                <button type="button" key={l} className="btn pequeno fantasma"
                  onClick={() => { setLogin(l); setSenha('123456') }}>{rotulo}</button>
              ))}
            </div>
          </div>
        </form>
      </main>
    </div>
  )
}
