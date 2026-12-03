import { useEffect, useState } from 'react'
import { api } from '../../services/api'
import { dataHora, TIPOS } from '../../utils/formato'
import { Aviso, Carregando, Etiqueta, Modal, Vagas, Vazio } from '../../components/Ui'

export default function MinhasDisciplinas() {
  const [disciplinas, setDisciplinas] = useState(null)
  const [erro, setErro] = useState('')
  const [aberta, setAberta] = useState(null)
  const [alunos, setAlunos] = useState(null)

  useEffect(() => {
    api('/api/professor/disciplinas').then(setDisciplinas).catch((e) => { setErro(e.message); setDisciplinas([]) })
  }, [])

  async function verAlunos(disciplina) {
    setAberta(disciplina)
    setAlunos(null)
    try {
      setAlunos(await api(`/api/professor/disciplinas/${disciplina.id}/alunos`))
    } catch (e) {
      setErro(e.message)
      setAberta(null)
    }
  }

  return (
    <section>
      <h1>Minhas disciplinas</h1>
      <p className="sub">Clique em uma disciplina para ver os alunos matriculados.</p>
      <Aviso onFechar={() => setErro('')}>{erro}</Aviso>
      {disciplinas === null ? <Carregando /> : disciplinas.length === 0 ? <Vazio>Você não leciona nenhuma disciplina.</Vazio> : (
        <div className="disciplinas">
          {disciplinas.map((d) => (
            <button key={d.id} className="cartao disciplina clicavel" onClick={() => verAlunos(d)}>
              <header>
                <span className="codigo">{d.codigo}</span>
                <Etiqueta status={d.status} />
              </header>
              <h3>{d.nome}</h3>
              <p className="sub">{d.cursoNome} · {d.semestre}</p>
              <Vagas inscritos={d.inscritos} vagas={d.vagas} />
              <strong className="inscritos">{d.inscritos} aluno(s) matriculado(s)</strong>
            </button>
          ))}
        </div>
      )}

      {aberta && (
        <Modal titulo={`${aberta.codigo} · ${aberta.nome}`} onFechar={() => setAberta(null)} largura={680}>
          {alunos === null ? <Carregando /> : alunos.length === 0 ? <Vazio>Nenhum aluno matriculado.</Vazio> : (
            <table className="tabela">
              <thead><tr><th>#</th><th>Aluno</th><th>Matrícula</th><th>Tipo</th><th>Data</th></tr></thead>
              <tbody>
                {alunos.map((a, i) => (
                  <tr key={a.alunoId}>
                    <td>{i + 1}</td><td>{a.nome}</td><td>{a.matricula}</td><td>{TIPOS[a.tipo]}</td><td>{dataHora(a.dataMatricula)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </Modal>
      )}
    </section>
  )
}
