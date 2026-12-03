package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CobrancaResponse;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.ItemCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CobrancaRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Implementação do sistema de cobranças: guarda na coleção "cobrancas" o que cada aluno
 * deve pagar por semestre (simula o sistema externo de cobranças da universidade).
 */
@Service
public class CobrancaService implements SistemaCobranca {

    private final CobrancaRepository cobrancas;
    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final AlunoRepository alunos;

    public CobrancaService(CobrancaRepository cobrancas, MatriculaRepository matriculas,
                           DisciplinaRepository disciplinas, AlunoRepository alunos) {
        this.cobrancas = cobrancas;
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.alunos = alunos;
    }

    @Override
    public void notificarMatriculas(String alunoId, String semestre) {
        List<Matricula> ativas = matriculas.findByAlunoIdAndSemestreAndStatus(alunoId, semestre,
                StatusMatricula.ATIVA);
        Map<String, Disciplina> porId = disciplinas.findAllById(
                        ativas.stream().map(Matricula::getDisciplinaId).toList())
                .stream().collect(Collectors.toMap(Disciplina::getId, Function.identity()));
        List<ItemCobranca> itens = ativas.stream()
                .map(m -> porId.get(m.getDisciplinaId()))
                .filter(d -> d != null)
                .sorted(Comparator.comparing(Disciplina::getCodigo))
                .map(d -> new ItemCobranca(d.getId(), d.getCodigo(), d.getNome(), d.getValor()))
                .toList();
        Cobranca cobranca = cobrancas.findByAlunoIdAndSemestre(alunoId, semestre)
                .orElseGet(() -> new Cobranca(alunoId, semestre));
        cobranca.atualizarItens(itens);
        cobrancas.save(cobranca);
    }

    @Override
    public int fecharSemestre(String semestre) {
        Set<String> alunosDoSemestre = matriculas.findBySemestre(semestre).stream()
                .map(Matricula::getAlunoId)
                .collect(Collectors.toSet());
        alunosDoSemestre.forEach(alunoId -> notificarMatriculas(alunoId, semestre));
        List<Cobranca> doSemestre = cobrancas.findBySemestre(semestre);
        doSemestre.forEach(c -> c.setFechada(true));
        cobrancas.saveAll(doSemestre);
        return doSemestre.size();
    }

    public List<CobrancaResponse> listar() {
        return paraResposta(cobrancas.findAllByOrderBySemestreDescAtualizadaEmDesc());
    }

    public List<CobrancaResponse> doAluno(String alunoId) {
        return paraResposta(cobrancas.findByAlunoIdOrderBySemestreDesc(alunoId));
    }

    private List<CobrancaResponse> paraResposta(List<Cobranca> lista) {
        Map<String, Aluno> alunosPorId = alunos.findAllById(lista.stream().map(Cobranca::getAlunoId)
                        .collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return lista.stream().map(c -> {
            Aluno aluno = alunosPorId.get(c.getAlunoId());
            return CobrancaResponse.de(c, aluno == null ? "(removido)" : aluno.getNome(),
                    aluno == null ? null : aluno.getMatricula());
        }).toList();
    }
}
