import { useEffect, useState } from 'react'
import { api } from '../../services/api'
import { dataHora, moeda } from '../../utils/formato'
import { Aviso, Carregando, Vazio } from '../../components/Ui'

export default function MinhasCobrancas() {
  const [cobrancas, setCobrancas] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api('/api/aluno/cobrancas').then(setCobrancas).catch((e) => { setErro(e.message); setCobrancas([]) })
  }, [])

  return (
    <section>
      <h1>Cobranças</h1>
      <p className="sub">Valores enviados ao sistema de cobranças a partir das suas matrículas ativas.</p>
      <Aviso>{erro}</Aviso>
      {cobrancas === null ? <Carregando /> : cobrancas.length === 0 ? <Vazio>Nenhuma cobrança ainda.</Vazio> : (
        cobrancas.map((c) => (
          <article key={c.id} className="cartao cobranca">
            <header>
              <h2>Semestre {c.semestre}</h2>
              <span className={`etiqueta ${c.fechada ? 'ativa' : 'aberta'}`}>{c.fechada ? 'Fechada' : 'Em aberto'}</span>
            </header>
            {c.itens.length === 0 ? <p className="sub">Nenhuma disciplina cobrada.</p> : (
              <table className="tabela">
                <tbody>
                  {c.itens.map((i) => (
                    <tr key={i.disciplinaId}><td><b>{i.codigo}</b> {i.nome}</td><td className="direita">{moeda(i.valor)}</td></tr>
                  ))}
                </tbody>
                <tfoot><tr><td>Total</td><td className="direita">{moeda(c.valorTotal)}</td></tr></tfoot>
              </table>
            )}
            <small className="sub">Atualizada em {dataHora(c.atualizadaEm)}{c.fechada ? '' : ' · muda a cada matrícula ou cancelamento até o fim do período'}</small>
          </article>
        ))
      )}
    </section>
  )
}
