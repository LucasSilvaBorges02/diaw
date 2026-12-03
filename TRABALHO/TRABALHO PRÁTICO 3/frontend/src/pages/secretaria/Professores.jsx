import Cadastro from '../../components/Cadastro'
import { Campo } from '../../components/Ui'

function Formulario({ dados, alterar, erros, editando }) {
  return (
    <>
      <Campo rotulo="Nome" erro={erros.nome} inteiro>
        <input value={dados.nome} onChange={(e) => alterar('nome', e.target.value)} autoFocus />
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

export default function Professores() {
  return (
    <Cadastro
      titulo="Professores"
      descricao="Professores acessam o sistema para ver os alunos matriculados nas suas disciplinas."
      endpoint="/api/secretaria/professores"
      nomeItem="Professor"
      vazio="Nenhum professor cadastrado."
      colunas={[
        { titulo: 'Nome', valor: (p) => <b>{p.nome}</b> },
        { titulo: 'Login', valor: (p) => <code>{p.login}</code> },
      ]}
      novo={() => ({ nome: '', login: '', senha: '' })}
      paraFormulario={(p) => ({ nome: p.nome, login: p.login, senha: '' })}
      Formulario={Formulario}
    />
  )
}
