import { useEffect, useState } from 'react'
import { api } from '../../services/api'
import { dataHora, moeda } from '../../utils/formato'
import { Aviso, Carregando, Vazio } from '../../components/Ui'

export default function Cobrancas() {
  const [cobrancas, setCobrancas] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api('/api/secretaria/cobrancas').then(setCobrancas).catch((e) => { setErro(e.message); setCobrancas([]) })
  }, [])

  const total = (cobrancas ?? []).reduce((s, c) => s + c.valorTotal, 0)

  return (
    <section>
      <h1>Sistema de cobranças</h1>
      <p className="sub">Notificações recebidas do sistema de matrículas: o que cada aluno deve pagar no semestre.</p>
      <Aviso>{erro}</Aviso>
      {cobrancas === null ? <Carregando /> : cobrancas.length === 0 ? <Vazio>Nenhuma cobrança registrada.</Vazio> : (
        <div className="cartao tabela-rolagem">
          <table className="tabela">
            <thead><tr><th>Semestre</th><th>Aluno</th><th>Disciplinas</th><th>Total</th><th>Situação</th><th>Atualizada</th></tr></thead>
            <tbody>
              {cobrancas.map((c) => (
                <tr key={c.id}>
                  <td>{c.semestre}</td>
                  <td><b>{c.alunoNome}</b><small>{c.alunoMatricula}</small></td>
                  <td>{c.itens.length === 0 ? '-' : c.itens.map((i) => i.codigo).join(', ')}</td>
                  <td>{moeda(c.valorTotal)}</td>
                  <td><span className={`etiqueta ${c.fechada ? 'ativa' : 'aberta'}`}>{c.fechada ? 'Fechada' : 'Em aberto'}</span></td>
                  <td>{dataHora(c.atualizadaEm)}</td>
                </tr>
              ))}
            </tbody>
            <tfoot><tr><td colSpan="3">Total</td><td>{moeda(total)}</td><td colSpan="2" /></tr></tfoot>
          </table>
        </div>
      )}
    </section>
  )
}
