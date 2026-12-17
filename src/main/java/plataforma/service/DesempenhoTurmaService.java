package plataforma.service;

import plataforma.dto.DesempenhoAtividadeTurmaResponse;
import plataforma.dto.DesempenhoTurmaResponse;
import plataforma.entidades.Atividade;
import plataforma.entidades.Avaliacao;
import plataforma.entidades.Estudante;
import plataforma.entidades.Submissao;
import plataforma.entidades.Turma;
import plataforma.enums.StatusSubmissao;
import plataforma.repositorio.AtividadeRepository;
import plataforma.repositorio.AvaliacaoRepository;
import plataforma.repositorio.SubmissaoRepository;
import plataforma.repositorio.TurmaRepository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Consulta US16: apresenta somente o desempenho do estudante autenticado
 * nas atividades de uma turma à qual ele pertence.
 */
@Service
public class DesempenhoTurmaService {

    private final TurmaRepository turmas;
    private final AtividadeRepository atividades;
    private final SubmissaoRepository submissoes;
    private final AvaliacaoRepository avaliacoes;
    private final EstudanteAutenticadoService estudanteAutenticado;
    private final CriterioNota criterioNota;

    public DesempenhoTurmaService(
            TurmaRepository turmas,
            AtividadeRepository atividades,
            SubmissaoRepository submissoes,
            AvaliacaoRepository avaliacoes,
            EstudanteAutenticadoService estudanteAutenticado,
            @Qualifier("ultimaVersaoStrategy") CriterioNota criterioNota) {

        this.turmas = turmas;
        this.atividades = atividades;
        this.submissoes = submissoes;
        this.avaliacoes = avaliacoes;
        this.estudanteAutenticado = estudanteAutenticado;
        this.criterioNota = criterioNota;
    }

    @Transactional(readOnly = true)
    public DesempenhoTurmaResponse consultar(Long turmaId, Principal principal) {
        Long estudanteId = estudanteAutenticado.obterId(principal);

        Turma turma = turmas.findById(turmaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Turma não encontrada"
            ));

        Estudante estudante = turma.estudantes.stream()
            .filter(e -> e.id.equals(estudanteId))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O estudante só pode consultar o próprio desempenho nas turmas das quais participa"
            ));

        List<Atividade> atividadesDaTurma =
            atividades.findByTurma_IdOrderByIdAsc(turmaId);

        List<Submissao> todasSubmissoes = atividadesDaTurma.stream()
            .flatMap(a -> submissoes
                .findByAtividadeIdOrderByDataHoraDesc(a.id)
                .stream())
            .filter(s -> s.estudante.id.equals(estudanteId))
            .toList();

        Map<Long, List<Submissao>> submissoesPorAtividade =
            todasSubmissoes.stream().collect(Collectors.groupingBy(
                s -> s.atividade.id
            ));

        List<Long> idsSubmissoesConcluidas = todasSubmissoes.stream()
            .filter(s -> s.status == StatusSubmissao.CONCLUIDA)
            .map(s -> s.id)
            .toList();

        Map<Long, List<Avaliacao>> avaliacoesPorSubmissao;
        if (idsSubmissoesConcluidas.isEmpty()) {
            avaliacoesPorSubmissao = Map.of();
        } else {
            avaliacoesPorSubmissao = avaliacoes
                .findBySubmissaoIdIn(idsSubmissoesConcluidas)
                .stream()
                .filter(this::notaValida)
                .collect(Collectors.groupingBy(a -> a.submissao.id));
        }

        List<DesempenhoAtividadeTurmaResponse> desempenhoAtividades =
            new ArrayList<>();
        List<Double> notasPorAtividade = new ArrayList<>();

        for (Atividade atividade : atividadesDaTurma) {
            List<Submissao> registros = submissoesPorAtividade
                .getOrDefault(atividade.id, List.of());

            Optional<Submissao> ultimaSubmissao = registros.stream()
                .max(Comparator
                    .comparingInt((Submissao s) -> s.versao)
                    .thenComparing(s -> s.dataHora));

            List<Avaliacao> notasDaAtividade = registros.stream()
                .filter(s -> s.status == StatusSubmissao.CONCLUIDA)
                .flatMap(s -> avaliacoesPorSubmissao
                    .getOrDefault(s.id, List.of()).stream())
                .toList();

            Avaliacao avaliacaoSelecionada = criterioNota
                .selecionar(notasDaAtividade)
                .orElse(null);

            Double nota = avaliacaoSelecionada == null
                ? null
                : avaliacaoSelecionada.nota;

            if (nota != null) {
                notasPorAtividade.add(nota);
            }

            desempenhoAtividades.add(new DesempenhoAtividadeTurmaResponse(
                atividade.id,
                atividade.titulo,
                registros.size(),
                ultimaSubmissao.map(s -> s.status).orElse(null),
                nota
            ));
        }

        boolean possuiNotas = !notasPorAtividade.isEmpty();
        Double media = possuiNotas
            ? notasPorAtividade.stream().mapToDouble(Double::doubleValue).average().orElseThrow()
            : null;
        Double maior = possuiNotas
            ? notasPorAtividade.stream().mapToDouble(Double::doubleValue).max().orElseThrow()
            : null;
        Double menor = possuiNotas
            ? notasPorAtividade.stream().mapToDouble(Double::doubleValue).min().orElseThrow()
            : null;

        return new DesempenhoTurmaResponse(
            turma.id,
            turma.nome,
            estudante.id,
            estudante.nome,
            media,
            maior,
            menor,
            notasPorAtividade.size(),
            desempenhoAtividades
        );
    }

    private boolean notaValida(Avaliacao avaliacao) {
        return avaliacao.nota != null
            && Double.isFinite(avaliacao.nota)
            && avaliacao.nota >= 0
            && avaliacao.nota <= 10;
    }
}
