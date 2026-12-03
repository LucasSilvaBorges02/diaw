export const moeda = (valor) =>
  Number(valor ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

export const data = (iso) => (iso ? new Date(`${iso.slice(0, 10)}T12:00:00`).toLocaleDateString('pt-BR') : '-')

export const dataHora = (iso) =>
  iso ? new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' }) : '-'

export const PERFIS = { ALUNO: 'Aluno', PROFESSOR: 'Professor', SECRETARIA: 'Secretaria' }

export const STATUS_DISCIPLINA = { ABERTA: 'Aberta', ATIVA: 'Ativa', CANCELADA: 'Cancelada' }

export const STATUS_MATRICULA = { ATIVA: 'Ativa', CANCELADA: 'Cancelada', DISCIPLINA_CANCELADA: 'Disciplina cancelada' }

export const TIPOS = { OBRIGATORIA: 'Obrigatória', OPTATIVA: 'Optativa' }

export const inicioPorPerfil = { ALUNO: '/aluno/matricula', PROFESSOR: '/professor/disciplinas', SECRETARIA: '/secretaria/periodos' }
