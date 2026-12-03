import { useCallback } from 'react'
import Cadastro from '../../components/Cadastro'
import { Campo } from '../../components/Ui'
import { api } from '../../services/api'

function Formulario({ dados, alterar, erros, editando, extras }) {
  return (
    <>
      <Campo rotulo="Nome" erro={erros.nome} inteiro>
        <input value={dados.nome} onChange={(e) => alterar('nome', e.target.value)} autoFocus />
      </Campo>
      <Campo rotulo="Matrícula (RA)" erro={erros.matricula}>
        <input value={dados.matricula} onChange={(e) => alterar('matricula', e.target.value)} />
      </Campo>
      <Campo rotulo="Curso" erro={erros.cursoId}>
        <select value={dados.cursoId} onChange={(e) => alterar('cursoId', e.target.value)}>
          <option value="">Selecione...</option>
          {extras.cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
        </select>
      </Campo>
      <Campo rotulo="Login" erro={erros.login}>
        <input value={dados.login} onChange={(e) => alterar('login', e.target.value)} autoComplete="off" />
      </Campo>
      <Campo rotulo={editando ? 'Nova senha (deixe em branco para manter)' : 'Senha (mín. 6 caracteres)'} erro={erros.senha}>
        <input type="password" value={dados.senha} onChange={(e) => alterar('senha', e.target.value)} autoComplete="new-password" />
      </Campo>
    </>
  )
}

export default function Alunos() {
  const carregarExtras = useCallback(async () => ({ cursos: await api('/api/secretaria/cursos') }), [])
  return (
    <Cadastro
      titulo="Alunos"
      descricao="Cadastro dos alunos e das senhas que eles usam para acessar o sistema."
      endpoint="/api/secretaria/alunos"
      nomeItem="Aluno"
      vazio="Nenhum aluno cadastrado."
      carregarExtras={carregarExtras}
      colunas={[
        { titulo: 'Nome', valor: (a) => <b>{a.nome}</b> },
        { titulo: 'Matrícula', valor: (a) => a.matricula },
        { titulo: 'Curso', valor: (a, extras) => extras.cursos?.find((c) => c.id === a.cursoId)?.nome ?? '-' },
        { titulo: 'Login', valor: (a) => <code>{a.login}</code> },
      ]}
      novo={(extras) => ({ nome: '', matricula: '', cursoId: extras.cursos?.[0]?.id ?? '', login: '', senha: '' })}
      paraFormulario={(a) => ({ nome: a.nome, matricula: a.matricula, cursoId: a.cursoId, login: a.login, senha: '' })}
      Formulario={Formulario}
    />
  )
}
