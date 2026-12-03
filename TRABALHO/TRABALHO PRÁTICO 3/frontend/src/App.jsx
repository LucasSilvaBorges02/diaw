import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './context/AuthContext'
import { inicioPorPerfil } from './utils/formato'
import Layout from './components/Layout'
import Login from './pages/Login'
import Matricula from './pages/aluno/Matricula'
import MinhasCobrancas from './pages/aluno/MinhasCobrancas'
import MinhasDisciplinas from './pages/professor/MinhasDisciplinas'
import Periodos from './pages/secretaria/Periodos'
import Cursos from './pages/secretaria/Cursos'
import Disciplinas from './pages/secretaria/Disciplinas'
import Alunos from './pages/secretaria/Alunos'
import Professores from './pages/secretaria/Professores'
import Cobrancas from './pages/secretaria/Cobrancas'

/** Só deixa entrar quem está logado e tem o perfil certo. */
function Area({ perfil }) {
  const { usuario } = useAuth()
  if (!usuario) return <Navigate to="/login" replace />
  if (usuario.perfil !== perfil) return <Navigate to={inicioPorPerfil[usuario.perfil]} replace />
  return <Layout />
}

function Inicio() {
  const { usuario } = useAuth()
  return <Navigate to={usuario ? inicioPorPerfil[usuario.perfil] : '/login'} replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      <Route path="/aluno" element={<Area perfil="ALUNO" />}>
        <Route path="matricula" element={<Matricula />} />
        <Route path="cobrancas" element={<MinhasCobrancas />} />
      </Route>

      <Route path="/professor" element={<Area perfil="PROFESSOR" />}>
        <Route path="disciplinas" element={<MinhasDisciplinas />} />
      </Route>

      <Route path="/secretaria" element={<Area perfil="SECRETARIA" />}>
        <Route path="periodos" element={<Periodos />} />
        <Route path="disciplinas" element={<Disciplinas />} />
        <Route path="cursos" element={<Cursos />} />
        <Route path="alunos" element={<Alunos />} />
        <Route path="professores" element={<Professores />} />
        <Route path="cobrancas" element={<Cobrancas />} />
      </Route>

      <Route path="*" element={<Inicio />} />
    </Routes>
  )
}
