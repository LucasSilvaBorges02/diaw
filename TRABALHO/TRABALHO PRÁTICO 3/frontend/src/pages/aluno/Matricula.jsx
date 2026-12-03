import { useCallback, useEffect, useMemo, useState } from 'react'
import { api } from '../../services/api'
import { data, moeda, TIPOS } from '../../utils/formato'
import { Aviso, Carregando, Etiqueta, Vagas, Vazio } from '../../components/Ui'

const LIMITES = { OBRIGATORIA: 4, OPTATIVA: 2 }

export default function Matricula() {
  const [periodo, setPeriodo] = useState(undefined)
  const [disponiveis, setDisponiveis] = useState(null)
  const [minhas, setMinhas] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [ocupado, setOcupado] = useState(null)

  const carregar = useCallback(async () => {
    try {
      const [p, d, m] = await Promise.all([
        api('/api/periodos/atual'),
        api('/api/aluno/disciplinas'),
        api('/api/aluno/matriculas'),
      ])
      setPeriodo(p)
      setDisponiveis(d)
      setMinhas(m)
    } catch (e) {
      setErro(e.message)
      setPeriodo(null)
      setDisponiveis([])
      setMinhas([])
    }
  }, [])

  useEffect(() => { carregar() }, [carregar])

  const doSemestre = useMemo(
    () => (minhas ?? []).filter((m) => m.semestre === periodo?.semestre),
    [minhas, periodo],
  )
  const ativas = doSemestre.filter((m) => m.status === 'ATIVA')
  const contagem = {
    OBRIGATORIA: ativas.filter((m) => m.tipo === 'OBRIGATORIA').length,
    OPTATIVA: ativas.filter((m) => m.tipo === 'OPTATIVA').length,
  }
  const idsMatriculados = new Set(ativas.map((m) => m.disciplina?.id))
  const totalCreditos = ativas.reduce((s, m) => s + (m.disciplina?.creditos ?? 0), 0)
  const totalValor = ativas.reduce((s, m) => s + (m.disciplina?.valor ?? 0), 0)
  const historico = (minhas ?? []).filter((m) => !doSemestre.includes(m) || m.status !== 'ATIVA')
  const aberto = Boolean(periodo?.aberto)

  async function matricular(disciplina, tipo) {
    setErro('')
    setSucesso('')
    setOcupado(disciplina.id + tipo)
    try {
      await api('/api/aluno/matriculas', { metodo: 'POST', corpo: { disciplinaId: disciplina.id, tipo } })
      setSucesso(`Matrícula em ${disciplina.nome} (${TIPOS[tipo].toLowerCase()}) confirmada. O sistema de cobranças foi notificado.`)
      await carregar()
    } catch (e) {
      setErro(e.message)
    } finally {
      setOcupado(null)
    }
  }

  async function cancelar(matricula) {
    if (!window.confirm(`Cancelar a matrícula em ${matricula.disciplina?.nome}?`)) return
    setErro('')
    setSucesso('')
    setOcupado(matricula.id)
    try {
      await api(`/api/aluno/matriculas/${matricula.id}/cancelar`, { metodo: 'PATCH' })
      setSucesso(`Matrícula em ${matricula.disciplina?.nome} cancelada.`)
      await carregar()
    } catch (e) {
      setErro(e.message)
    } finally {
      setOcupado(null)
    }
  }

  if (periodo === undefined) return <Carregando />

  return (
    <section>
      <h1>Matrícula</h1>

      <div className={`periodo-banner ${aberto ? 'aberto' : 'fechado'}`}>
        {periodo ? (
          <>
            <div>
              <small>Semestre</small>
              <strong>{periodo.semestre}</strong>
            </div>
            <div>
              <small>Período de matrículas</small>
              <strong>{data(periodo.dataInicio)} a {data(periodo.dataFim)}</strong>
            </div>
            <span className="etiqueta-periodo">{aberto ? 'Matrículas abertas' : periodo.encerrado ? 'Período encerrado' : 'Fora do período'}</span>
          </>
        ) : <span>Nenhum período de matrículas cadastrado pela secretaria.</span>}
      </div>

      <Aviso onFechar={() => setErro('')}>{erro}</Aviso>
      <Aviso tipo="ok" onFechar={() => setSucesso('')}>{sucesso}</Aviso>

      <div className="resumo">
        {Object.entries(LIMITES).map(([tipo, limite]) => (
          <div key={tipo} className={`cartao contador ${contagem[tipo] >= limite ? 'cheio' : ''}`}>
            <small>{tipo === 'OBRIGATORIA' ? 'Obrigatórias (1ª opção)' : 'Optativas (alternativas)'}</small>
            <strong>{contagem[tipo]}<span>/{limite}</span></strong>
          </div>
        ))}
        <div className="cartao contador">
          <small>Créditos no semestre</small>
          <strong>{totalCreditos}</strong>
        </div>
        <div className="cartao contador">
          <small>Valor a ser cobrado</small>
          <strong className="valor">{moeda(totalValor)}</strong>
        </div>
      </div>

      <h2>Minhas matrículas em {periodo?.semestre ?? '-'}</h2>
      {ativas.length === 0 ? <Vazio>Você ainda não está matriculado em nenhuma disciplina deste semestre.</Vazio> : (
        <div className="cartao tabela-rolagem">
          <table className="tabela">
            <thead><tr><th>Disciplina</th><th>Tipo</th><th>Professor</th><th>Créditos</th><th>Valor</th><th>Turma</th><th /></tr></thead>
            <tbody>
              {ativas.map((m) => (
                <tr key={m.id}>
                  <td><b>{m.disciplina?.codigo}</b> {m.disciplina?.nome}</td>
                  <td><span className={`tipo ${m.tipo.toLowerCase()}`}>{TIPOS[m.tipo]}</span></td>
                  <td>{m.disciplina?.professorNome}</td>
                  <td>{m.disciplina?.creditos}</td>
                  <td>{moeda(m.disciplina?.valor)}</td>
                  <td><Etiqueta status={m.disciplina?.status} /></td>
                  <td>
                    <div className="acoes-linha">
                      <button className="btn pequeno perigo" disabled={!aberto || ocupado === m.id} onClick={() => cancelar(m)}>
                        Cancelar
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <h2>Disciplinas disponíveis</h2>
      {disponiveis === null ? <Carregando /> : disponiveis.length === 0 ? (
        <Vazio>Nenhuma disciplina do seu curso aberta para matrícula neste período.</Vazio>
      ) : (
        <div className="disciplinas">
          {disponiveis.map((d) => {
            const jaMatriculado = idsMatriculados.has(d.id)
            const lotada = d.vagas <= 0
            return (
              <article key={d.id} className={`cartao disciplina ${jaMatriculado ? 'matriculado' : ''}`}>
                <header>
                  <span className="codigo">{d.codigo}</span>
                  {jaMatriculado && <span className="etiqueta ativa">Matriculado</span>}
                  {lotada && !jaMatriculado && <span className="etiqueta cancelada">Lotada</span>}
                </header>
                <h3>{d.nome}</h3>
                <p className="sub">{d.professorNome} · {d.creditos} créditos · {moeda(d.valor)}</p>
                <Vagas inscritos={d.inscritos} vagas={d.vagas} />
                {!jaMatriculado && (
                  <div className="acoes">
                    {Object.keys(LIMITES).map((tipo) => (
                      <button key={tipo} className={`btn pequeno ${tipo === 'OPTATIVA' ? 'fantasma' : ''}`}
                        disabled={!aberto || lotada || contagem[tipo] >= LIMITES[tipo] || ocupado === d.id + tipo}
                        onClick={() => matricular(d, tipo)}>
                        + {TIPOS[tipo]}
                      </button>
                    ))}
                  </div>
                )}
              </article>
            )
          })}
        </div>
      )}

      {historico.length > 0 && (
        <details className="historico">
          <summary>Histórico ({historico.length})</summary>
          <table className="tabela">
            <thead><tr><th>Semestre</th><th>Disciplina</th><th>Tipo</th><th>Situação</th></tr></thead>
            <tbody>
              {historico.map((m) => (
                <tr key={m.id}>
                  <td>{m.semestre}</td>
                  <td>{m.disciplina?.codigo} {m.disciplina?.nome}</td>
                  <td>{TIPOS[m.tipo]}</td>
                  <td><Etiqueta status={m.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </details>
      )}
    </section>
  )
}
