package plataforma.service;

import plataforma.dto.PosicaoRankingResponse;
import plataforma.dto.RankingResponse;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Consulta US17: ranking de atividade e de turma, com desempate estável.
 * A pontuação da turma é a média das notas selecionadas nas atividades avaliadas.
 */
@Service
public class RankingService {

    private static final String CRITERIO_ATIVIDADE =
        "Nota da atividade (critério de seleção: última versão avaliada)";
    private static final String CRITERIO_TURMA =
        "Média das notas das atividades avaliadas (critério de seleção: última versão avaliada)";

    private final TurmaRepository turmas;
    private final AtividadeRepository atividades;
    private final SubmissaoRepository submissoes;
    private final AvaliacaoRepository avaliacoes;
    private final AcessoRankingService acesso;
    private final CriterioNota criterioNota;

    public RankingService(
            TurmaRepository turmas,
            AtividadeRepository atividades,
            SubmissaoRepository submissoes,
            AvaliacaoRepository avaliacoes,
            AcessoRankingService acesso,
            @Qualifier("ultimaVersaoStrategy") CriterioNota criterioNota) {
        this.turmas = turmas;
        this.atividades = atividades;
        this.submissoes = submissoes;
        this.avaliacoes = avaliacoes;
        this.acesso = acesso;
        this.criterioNota = criterioNota;
    }

    @Transactional(readOnly = true)
    public RankingResponse consultarRankingTurma(
            Long turmaId, Principal principal) {

        Turma turma = turmas.findById(turmaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Turma não encontrada"
            ));

        acesso.validarAcesso(turma, principal);

        List<Estudante> estudantesDaTurma = turma.estudantes.stream()
            .sorted(comparadorEstudante())
            .toList();

        List<Atividade> atividadesDaTurma =
            atividades.findByTurma_IdOrderByIdAsc(turmaId);

        Map<Long, List<Double>> notasPorEstudante = new HashMap<>();
        estudantesDaTurma.forEach(e -> notasPorEstudante.put(e.id, new ArrayList<>()));

        for (Atividade atividade : atividadesDaTurma) {
            Map<Long, Double> notasDestaAtividade =
                notasSelecionadas(atividade, estudantesDaTurma);

            notasDestaAtividade.forEach((estudanteId, nota) ->
                notasPorEstudante
                    .computeIfAbsent(estudanteId, id -> new ArrayList<>())
                    .add(nota)
            );
        }

        List<LinhaRanking> linhas = estudantesDaTurma.stream()
            .map(estudante -> {
                List<Double> notas = notasPorEstudante
                    .getOrDefault(estudante.id, List.of());
                double pontuacao = notas.isEmpty()
                    ? 0.0
                    : notas.stream().mapToDouble(Double::doubleValue)
                        .average().orElse(0.0);

                return new LinhaRanking(
                    estudante.id,
                    estudante.nome,
                    arredondar(pontuacao),
                    notas.size()
                );
            })
            .toList();

        return new RankingResponse(
            "TURMA",
            turma.id,
            turma.nome,
            null,
            null,
            CRITERIO_TURMA,
            posicionar(linhas)
        );
    }

    @Transactional(readOnly = true)
    public RankingResponse consultarRankingAtividade(
            Long atividadeId, Principal principal) {

        Atividade atividade = atividades.findById(atividadeId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Atividade não encontrada"
            ));

        acesso.validarAcesso(atividade.turma, principal);

        List<Estudante> participantes = atividade.participantes.stream()
            .sorted(comparadorEstudante())
            .toList();

        Map<Long, Double> notas =
            notasSelecionadas(atividade, participantes);

        List<LinhaRanking> linhas = participantes.stream()
            .map(estudante -> {
                Double nota = notas.get(estudante.id);
                return new LinhaRanking(
                    estudante.id,
                    estudante.nome,
                    arredondar(nota == null ? 0.0 : nota),
                    nota == null ? 0 : 1
                );
            })
            .toList();

        return new RankingResponse(
            "ATIVIDADE",
            atividade.turma.id,
            atividade.turma.nome,
            atividade.id,
            atividade.titulo,
            CRITERIO_ATIVIDADE,
            posicionar(linhas)
        );
    }

    /**
     * Retorna, para cada estudante participante, a nota selecionada entre
     * suas avaliações concluídas e válidas nesta atividade.
     */
    private Map<Long, Double> notasSelecionadas(
            Atividade atividade, Collection<Estudante> estudantesElegiveis) {

        Set<Long> idsElegiveis = estudantesElegiveis.stream()
            .map(e -> e.id)
            .collect(Collectors.toSet());

        List<Submissao> registros = submissoes
            .findByAtividadeIdOrderByDataHoraDesc(atividade.id)
            .stream()
            .filter(s -> idsElegiveis.contains(s.estudante.id))
            .filter(s -> s.status == StatusSubmissao.CONCLUIDA)
            .toList();

        List<Long> idsSubmissoes = registros.stream()
            .map(s -> s.id)
            .toList();

        if (idsSubmissoes.isEmpty()) {
            return Map.of();
        }

        Map<Long, List<Avaliacao>> avaliacoesPorEstudante =
            avaliacoes.findBySubmissaoIdIn(idsSubmissoes).stream()
                .filter(this::notaValida)
                .collect(Collectors.groupingBy(
                    a -> a.submissao.estudante.id
                ));

        Map<Long, Double> resultado = new HashMap<>();
        for (Estudante estudante : estudantesElegiveis) {
            criterioNota.selecionar(
                avaliacoesPorEstudante.getOrDefault(estudante.id, List.of())
            ).ifPresent(a -> resultado.put(estudante.id, a.nota));
        }
        return resultado;
    }

    private boolean notaValida(Avaliacao avaliacao) {
        return avaliacao.nota != null
            && Double.isFinite(avaliacao.nota)
            && avaliacao.nota >= 0
            && avaliacao.nota <= 10;
    }

    private List<PosicaoRankingResponse> posicionar(List<LinhaRanking> linhas) {
        List<LinhaRanking> ordenadas = linhas.stream()
            .sorted(Comparator
                .comparingDouble(LinhaRanking::pontuacao).reversed()
                .thenComparing(LinhaRanking::nome,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(LinhaRanking::estudanteId))
            .toList();

        List<PosicaoRankingResponse> resultado = new ArrayList<>();
        Double pontuacaoAnterior = null;
        int posicaoAnterior = 0;

        for (int i = 0; i < ordenadas.size(); i++) {
            LinhaRanking linha = ordenadas.get(i);
            int posicao = pontuacaoAnterior != null
                    && Double.compare(pontuacaoAnterior, linha.pontuacao) == 0
                ? posicaoAnterior
                : i + 1;

            resultado.add(new PosicaoRankingResponse(
                posicao,
                linha.estudanteId,
                linha.nome,
                linha.pontuacao,
                linha.quantidadeAtividadesAvaliadas
            ));

            pontuacaoAnterior = linha.pontuacao;
            posicaoAnterior = posicao;
        }

        return resultado;
    }

    private Comparator<Estudante> comparadorEstudante() {
        return Comparator
            .comparing((Estudante e) -> e.nome,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(e -> e.id);
    }

    private double arredondar(double valor) {
        return BigDecimal.valueOf(valor)
            .setScale(2, RoundingMode.HALF_UP)
            .doubleValue();
    }

    private record LinhaRanking(
            Long estudanteId,
            String nome,
            double pontuacao,
            long quantidadeAtividadesAvaliadas) {
    }
}

