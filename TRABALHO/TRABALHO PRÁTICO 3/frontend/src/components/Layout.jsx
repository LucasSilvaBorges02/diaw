import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { PERFIS } from '../utils/formato'

const MENUS = {
  ALUNO: [
    ['/aluno/matricula', 'Matrícula'],
    ['/aluno/cobrancas', 'Cobranças'],
  ],
  PROFESSOR: [['/professor/disciplinas', 'Minhas disciplinas']],
  SECRETARIA: [
    ['/secretaria/periodos', 'Períodos'],
    ['/secretaria/disciplinas', 'Currículo'],
    ['/secretaria/cursos', 'Cursos'],
    ['/secretaria/alunos', 'Alunos'],
    ['/secretaria/professores', 'Professores'],
    ['/secretaria/cobrancas', 'Cobranças'],
  ],
}

export default function Layout() {
  const { usuario, sair } = useAuth()
  const navegar = useNavigate()

  function deslogar() {
    sair()
    navegar('/login')
  }

  return (
    <>
      <header className="topo">
        <div className="marca">
          <img src="/logo.svg" alt="" />
          <span>Matrícula<b>Fácil</b></span>
        </div>
        <nav>
          {MENUS[usuario.perfil].map(([para, rotulo]) => (
            <NavLink key={para} to={para}>{rotulo}</NavLink>
          ))}
        </nav>
        <div className="quem">
          <span>
            <strong>{usuario.nome}</strong>
            <small>{PERFIS[usuario.perfil]}{usuario.matricula ? ` · ${usuario.matricula}` : ''}</small>
          </span>
          <button className="btn fantasma" onClick={deslogar}>Sair</button>
        </div>
      </header>
      <main className="conteudo"><Outlet /></main>
    </>
  )
}
