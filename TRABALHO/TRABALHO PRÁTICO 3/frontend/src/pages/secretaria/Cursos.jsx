import Cadastro from '../../components/Cadastro'
import { Campo } from '../../components/Ui'

function Formulario({ dados, alterar, erros }) {
  return (
    <>
      <Campo rotulo="Nome do curso" erro={erros.nome} inteiro>
        <input value={dados.nome} onChange={(e) => alterar('nome', e.target.value)} autoFocus />
      </Campo>
      <Campo rotulo="Créditos" erro={erros.creditos}>
        <input type="number" min="1" value={dados.creditos} onChange={(e) => alterar('creditos', e.target.value === '' ? '' : Number(e.target.value))} />
      </Campo>
    </>
  )
}

export default function Cursos() {
  return (
    <Cadastro
      titulo="Cursos"
      descricao="Cada curso tem um nome, um número de créditos e é constituído por várias disciplinas."
      endpoint="/api/secretaria/cursos"
      nomeItem="Curso"
      vazio="Nenhum curso cadastrado."
      colunas={[
        { titulo: 'Curso', valor: (c) => <b>{c.nome}</b> },
        { titulo: 'Créditos', valor: (c) => c.creditos },
        { titulo: 'Disciplinas', valor: (c) => c.totalDisciplinas },
      ]}
      novo={() => ({ nome: '', creditos: 3600 })}
      paraFormulario={(c) => ({ nome: c.nome, creditos: c.creditos })}
      Formulario={Formulario}
    />
  )
}
