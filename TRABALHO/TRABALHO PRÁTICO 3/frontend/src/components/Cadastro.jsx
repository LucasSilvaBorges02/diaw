import { useCallback, useEffect, useState } from 'react'
import { api } from '../services/api'
import { Aviso, Carregando, Modal, Vazio } from './Ui'

/**
 * Tela genérica de cadastro (listar, criar, editar e remover) usada pela secretaria.
 * - colunas: [{ titulo, valor: (item) => conteúdo }]
 * - Formulario: componente que recebe { dados, alterar, erros, editando, extras }
 */
export default function Cadastro({ titulo, descricao, endpoint, colunas, vazio, novo, paraFormulario,
  Formulario, nomeItem, carregarExtras, acoesExtras }) {
  const [itens, setItens] = useState(null)
  const [extras, setExtras] = useState({})
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [edicao, setEdicao] = useState(null) // { id, dados }
  const [erros, setErros] = useState({})
  const [erroForm, setErroForm] = useState('')
  const [salvando, setSalvando] = useState(false)

  const carregar = useCallback(async () => {
    try {
      const [lista, outros] = await Promise.all([api(endpoint), carregarExtras ? carregarExtras() : {}])
      setItens(lista)
      setExtras(outros)
    } catch (e) {
      setErro(e.message)
      setItens([])
    }
  }, [endpoint, carregarExtras])

  useEffect(() => { carregar() }, [carregar])

  function abrir(item) {
    setErros({})
    setErroForm('')
    setEdicao(item ? { id: item.id, dados: paraFormulario(item) } : { id: null, dados: novo(extras) })
  }

  const alterar = (campo, valor) => {
    setEdicao((e) => ({ ...e, dados: { ...e.dados, [campo]: valor } }))
    setErros((e) => ({ ...e, [campo]: undefined }))
  }

  async function salvar(e) {
    e.preventDefault()
    setSalvando(true)
    setErroForm('')
    try {
      const editando = Boolean(edicao.id)
      await api(editando ? `${endpoint}/${edicao.id}` : endpoint, { metodo: editando ? 'PUT' : 'POST', corpo: edicao.dados })
      setSucesso(editando ? 'Alterações salvas.' : 'Cadastro realizado.')
      setEdicao(null)
      carregar()
    } catch (erro) {
      setErroForm(erro.message)
      setErros(erro.campos ?? {})
    } finally {
      setSalvando(false)
    }
  }

  async function remover(item) {
    if (!window.confirm(`Remover este registro?`)) return
    try {
      await api(`${endpoint}/${item.id}`, { metodo: 'DELETE' })
      setSucesso('Registro removido.')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  return (
    <section>
      <div className="titulo">
        <div>
          <h1>{titulo}</h1>
          {descricao && <p className="sub">{descricao}</p>}
        </div>
        <button className="btn" onClick={() => abrir(null)}>+ Novo</button>
      </div>
      <Aviso onFechar={() => setErro('')}>{erro}</Aviso>
      <Aviso tipo="ok" onFechar={() => setSucesso('')}>{sucesso}</Aviso>

      {itens === null ? <Carregando /> : itens.length === 0 ? <Vazio>{vazio}</Vazio> : (
        <div className="cartao tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>{colunas.map((c) => <th key={c.titulo}>{c.titulo}</th>)}<th /></tr>
            </thead>
            <tbody>
              {itens.map((item) => (
                <tr key={item.id}>
                  {colunas.map((c) => <td key={c.titulo}>{c.valor(item, extras)}</td>)}
                  <td>
                    <div className="acoes-linha">
                      {acoesExtras?.(item)}
                      <button className="btn pequeno fantasma" onClick={() => abrir(item)}>Editar</button>
                      <button className="btn pequeno perigo" onClick={() => remover(item)}>Remover</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {edicao && (
        <Modal titulo={edicao.id ? `Editar ${nomeItem.toLowerCase()}` : `Novo(a) ${nomeItem.toLowerCase()}`}
          onFechar={() => setEdicao(null)}>
          <form className="form" onSubmit={salvar} noValidate>
            <div className="grade">
              <Formulario dados={edicao.dados} alterar={alterar} erros={erros} editando={Boolean(edicao.id)} extras={extras} />
            </div>
            <Aviso>{erroForm}</Aviso>
            <div className="acoes">
              <button type="button" className="btn fantasma" onClick={() => setEdicao(null)}>Cancelar</button>
              <button className="btn" disabled={salvando}>{salvando ? 'Salvando...' : 'Salvar'}</button>
            </div>
          </form>
        </Modal>
      )}
    </section>
  )
}
