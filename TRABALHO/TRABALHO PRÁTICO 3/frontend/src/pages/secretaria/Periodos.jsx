import { useCallback, useEffect, useState } from 'react'
import { api } from '../../services/api'
import { data } from '../../utils/formato'
import { Aviso, Campo, Carregando, Etiqueta, Modal, Vazio } from '../../components/Ui'

function proximoSemestre() {
  const hoje = new Date()
  return hoje.getMonth() < 6 ? `${hoje.getFullYear()}/2` : `${hoje.getFullYear() + 1}/1`
}

const hojeIso = () => new Date().toISOString().slice(0, 10)

export default function Periodos() {
  const [periodos, setPeriodos] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [novo, setNovo] = useState(null)
  const [erros, setErros] = useState({})
  const [resultado, setResultado] = useState(null)
  const [encerrando, setEncerrando] = useState(null)

  const carregar = useCallback(() => {
    api('/api/secretaria/periodos').then(setPeriodos).catch((e) => { setErro(e.message); setPeriodos([]) })
  }, [])

  useEffect(() => { carregar() }, [carregar])

  async function criar(e) {
    e.preventDefault()
    try {
      await api('/api/secretaria/periodos', { metodo: 'POST', corpo: novo })
      setNovo(null)
      setSucesso('Período de matrículas criado.')
      carregar()
    } catch (erro) {
      setErros({ ...(erro.campos ?? {}), geral: erro.message })
    }
  }

  async function encerrar(periodo) {
    if (!window.confirm(`Encerrar o período ${periodo.semestre}? Disciplinas com menos de 3 alunos serão canceladas e as cobranças serão fechadas.`)) return
    setEncerrando(periodo.id)
    try {
      setResultado(await api(`/api/secretaria/periodos/${periodo.id}/encerrar`, { metodo: 'POST' }))
      carregar()
    } catch (e) {
      setErro(e.message)
    } finally {
      setEncerrando(null)
    }
  }

  return (
    <section>
      <div className="titulo">
        <div>
          <h1>Períodos de matrícula</h1>
          <p className="sub">Durante o período, os alunos podem se matricular e cancelar matrículas. Ao encerrar, o sistema decide quais disciplinas vão ocorrer.</p>
        </div>
        <button className="btn" onClick={() => { setErros({}); setNovo({ semestre: proximoSemestre(), dataInicio: hojeIso(), dataFim: hojeIso() }) }}>+ Novo período</button>
      </div>
      <Aviso onFechar={() => setErro('')}>{erro}</Aviso>
      <Aviso tipo="ok" onFechar={() => setSucesso('')}>{sucesso}</Aviso>

      {periodos === null ? <Carregando /> : periodos.length === 0 ? <Vazio>Nenhum período cadastrado.</Vazio> : (
        <div className="periodos">
          {periodos.map((p) => (
            <article key={p.id} className={`cartao periodo ${p.aberto ? 'aberto' : ''}`}>
              <header>
                <h2>{p.semestre}</h2>
                <span className={`etiqueta ${p.aberto ? 'aberta' : p.encerrado ? 'cancelada' : ''}`}>
                  {p.aberto ? 'Aberto' : p.encerrado ? 'Encerrado' : 'Fora das datas'}
                </span>
              </header>
              <p>{data(p.dataInicio)} até {data(p.dataFim)}</p>
              {!p.encerrado && (
                <button className="btn perigo" disabled={encerrando === p.id} onClick={() => encerrar(p)}>
                  {encerrando === p.id ? 'Encerrando...' : 'Encerrar período'}
                </button>
              )}
            </article>
          ))}
        </div>
      )}

      {novo && (
        <Modal titulo="Novo período de matrículas" onFechar={() => setNovo(null)}>
          <form className="form" onSubmit={criar} noValidate>
            <div className="grade">
              <Campo rotulo="Semestre (ex.: 2027/1)" erro={erros.semestre} inteiro>
                <input value={novo.semestre} onChange={(e) => setNovo({ ...novo, semestre: e.target.value })} />
              </Campo>
              <Campo rotulo="Início" erro={erros.dataInicio}>
                <input type="date" value={novo.dataInicio} onChange={(e) => setNovo({ ...novo, dataInicio: e.target.value })} />
              </Campo>
              <Campo rotulo="Fim" erro={erros.dataFim}>
                <input type="date" value={novo.dataFim} onChange={(e) => setNovo({ ...novo, dataFim: e.target.value })} />
              </Campo>
            </div>
            <Aviso>{erros.geral}</Aviso>
            <div className="acoes">
              <button type="button" className="btn fantasma" onClick={() => setNovo(null)}>Cancelar</button>
              <button className="btn">Criar período</button>
            </div>
          </form>
        </Modal>
      )}

      {resultado && (
        <Modal titulo={`Período ${resultado.periodo.semestre} encerrado`} onFechar={() => setResultado(null)} largura={720}>
          <p className="sub">{resultado.cobrancasEnviadas} cobrança(s) fechada(s) e enviada(s) ao sistema de cobranças.</p>
          <div className="grade">
            <div>
              <h3>✅ Vão ocorrer ({resultado.ativas.length})</h3>
              {resultado.ativas.length === 0 ? <Vazio>Nenhuma.</Vazio> : resultado.ativas.map((d) => (
                <p key={d.id}><b>{d.codigo}</b> {d.nome} <small className="sub">({d.inscritos} alunos)</small></p>
              ))}
            </div>
            <div>
              <h3>❌ Canceladas ({resultado.canceladas.length})</h3>
              {resultado.canceladas.length === 0 ? <Vazio>Nenhuma.</Vazio> : resultado.canceladas.map((d) => (
                <p key={d.id}><b>{d.codigo}</b> {d.nome} <Etiqueta status="CANCELADA" /></p>
              ))}
            </div>
          </div>
        </Modal>
      )}
    </section>
  )
}
