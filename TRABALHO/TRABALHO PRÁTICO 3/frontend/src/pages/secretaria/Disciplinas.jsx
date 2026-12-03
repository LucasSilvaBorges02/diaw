import { useCallback, useState } from 'react'
import Cadastro from '../../components/Cadastro'
import { Campo, Carregando, Etiqueta, Modal, Vagas, Vazio } from '../../components/Ui'
import { api } from '../../services/api'
import { moeda, TIPOS } from '../../utils/formato'

function Formulario({ dados, alterar, erros, extras }) {
  const numero = (campo) => (e) => alterar(campo, e.target.value === '' ? '' : Number(e.target.value))
  return (
    <>
      <Campo rotulo="Código" erro={erros.codigo}>
        <input value={dados.codigo} onChange={(e) => alterar('codigo', e.target.value.toUpperCase())} autoFocus />
      </Campo>
      <Campo rotulo="Semestre (ex.: 2027/1)" erro={erros.semestre}>
        <input value={dados.semestre} onChange={(e) => alterar('semestre', e.target.value)} />
      </Campo>
      <Campo rotulo="Nome" erro={erros.nome} inteiro>
        <input value={dados.nome} onChange={(e) => alterar('nome', e.target.value)} />
      </Campo>
      <Campo rotulo="Créditos" erro={erros.creditos}>
        <input type="number" min="1" value={dados.creditos} onChange={numero('creditos')} />
      </Campo>
      <Campo rotulo="Valor (R$)" erro={erros.valor}>
        <input type="number" min="0" step="0.01" value={dados.valor} onChange={numero('valor')} />
      </Campo>
      <Campo rotulo="Curso" erro={erros.cursoId}>
        <select value={dados.cursoId} onChange={(e) => alterar('cursoId', e.target.value)}>
          <option value="">Selecione...</option>
          {extras.cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
        </select>
      </Campo>
      <Campo rotulo="Professor" erro={erros.professorId}>
        <select value={dados.professorId} onChange={(e) => alterar('professorId', e.target.value)}>
          <option value="">Selecione...</option>
          {extras.professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
        </select>
      </Campo>
    </>
  )
}

export default function Disciplinas() {
  const [turma, setTurma] = useState(null)
  const [alunos, setAlunos] = useState(null)

  const carregarExtras = useCallback(async () => {
    const [cursos, professores, periodo] = await Promise.all([
      api('/api/secretaria/cursos'), api('/api/secretaria/professores'), api('/api/periodos/atual'),
    ])
    return { cursos, professores, semestre: periodo?.semestre ?? '' }
  }, [])

  async function verAlunos(disciplina) {
    setTurma(disciplina)
    setAlunos(null)
    setAlunos(await api(`/api/secretaria/disciplinas/${disciplina.id}/alunos`).catch(() => []))
  }

  return (
    <>
      <Cadastro
        titulo="Currículo do semestre"
        descricao="Disciplinas ofertadas em cada semestre, com curso, professor, créditos e valor cobrado."
        endpoint="/api/secretaria/disciplinas"
        nomeItem="Disciplina"
        vazio="Nenhuma disciplina cadastrada."
        carregarExtras={carregarExtras}
        colunas={[
          { titulo: 'Semestre', valor: (d) => d.semestre },
          { titulo: 'Disciplina', valor: (d) => <><b>{d.codigo}</b> {d.nome}<small>{d.cursoNome}</small></> },
          { titulo: 'Professor', valor: (d) => d.professorNome },
          { titulo: 'Créd.', valor: (d) => d.creditos },
          { titulo: 'Valor', valor: (d) => moeda(d.valor) },
          { titulo: 'Inscritos', valor: (d) => <Vagas inscritos={d.inscritos} vagas={d.vagas} /> },
          { titulo: 'Situação', valor: (d) => <Etiqueta status={d.status} /> },
        ]}
        novo={(extras) => ({
          codigo: '', nome: '', creditos: 4, valor: 500, semestre: extras.semestre ?? '',
          cursoId: extras.cursos?.[0]?.id ?? '', professorId: extras.professores?.[0]?.id ?? '',
        })}
        paraFormulario={(d) => ({
          codigo: d.codigo, nome: d.nome, creditos: d.creditos, valor: d.valor, semestre: d.semestre,
          cursoId: d.cursoId, professorId: d.professorId,
        })}
        Formulario={Formulario}
        acoesExtras={(d) => <button className="btn pequeno fantasma" onClick={() => verAlunos(d)}>Alunos</button>}
      />
      {turma && (
        <Modal titulo={`${turma.codigo} · ${turma.nome}`} onFechar={() => setTurma(null)} largura={640}>
          {alunos === null ? <Carregando /> : alunos.length === 0 ? <Vazio>Nenhum aluno matriculado.</Vazio> : (
            <table className="tabela">
              <thead><tr><th>Aluno</th><th>Matrícula</th><th>Tipo</th></tr></thead>
              <tbody>{alunos.map((a) => <tr key={a.alunoId}><td>{a.nome}</td><td>{a.matricula}</td><td>{TIPOS[a.tipo]}</td></tr>)}</tbody>
            </table>
          )}
        </Modal>
      )}
    </>
  )
}
