
package plataforma.service;

import plataforma.dto.*;
import plataforma.entidades.*;
import plataforma.enums.StatusAtividade;
import plataforma.enums.StatusSubmissao;
import plataforma.repositorio.*;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DesempenhoService {

    private final AtividadeRepository atividades;
    private final SubmissaoRepository submissoes;
    private final AvaliacaoRepository avaliacoes;
    private final CriterioNota criterioNota;

    public DesempenhoService(
            AtividadeRepository atividades,
            SubmissaoRepository submissoes,
            AvaliacaoRepository avaliacoes,
            @Qualifier("ultimaVersaoStrategy")
            CriterioNota criterioNota) {

        this.atividades = atividades;
        this.submissoes = submissoes;
        this.avaliacoes = avaliacoes;
        this.criterioNota = criterioNota;
    }

   
    @Transactional(readOnly = true)
    public DesempenhoAtividadeResponse consultarDesempenhoAtividade(
            Long atividadeId,
            Long professorId) {

        Atividade atividade = verificarAcesso(
            atividadeId,
            professorId
        );

        
        Set<Estudante> estudantes =
            atividade.turma.estudantes;

        Set<Long> idsEstudantes = estudantes.stream()
            .map(e -> e.id)
            .collect(Collectors.toSet());

        int quantidadeEstudantes = estudantes.size();

        
        List<Submissao> lista = submissoes
            .findByAtividadeIdOrderByDataHoraDesc(
                atividadeId
            )
            .stream()
            .filter(s -> idsEstudantes.contains(s.estudante.id))
            .toList();

        
        long estudantesComSubmissao = lista.stream()
            .map(s -> s.estudante.id)
            .distinct()
            .count();

        
        Map<Long, Long> quantidadePorEstudante =
            lista.stream()
                .collect(Collectors.groupingBy(
                    s -> s.estudante.id,
                    Collectors.counting()
                ));

        
        List<Long> idsConcluidos = lista.stream()
            .filter(s ->
                s.status == StatusSubmissao.CONCLUIDA
            )
            .map(s -> s.id)
            .toList();

        
        List<Avaliacao> avaliacoesValidas;

        if (idsConcluidos.isEmpty()) {
            avaliacoesValidas = List.of();
        } else {
            avaliacoesValidas = avaliacoes
                .findBySubmissaoIdIn(idsConcluidos)
                .stream()
                .filter(a ->
                    a.nota != null &&
                    Double.isFinite(a.nota) &&
                    a.nota >= 0 &&
                    a.nota <= 10
                )
                .toList();
        }

        long avaliacoesConcluidas =
            avaliacoesValidas.size();

       
        Map<Long, List<Avaliacao>> porEstudante =
            avaliacoesValidas.stream()
                .collect(Collectors.groupingBy(
                    a -> a.submissao.estudante.id
                ));

       
        List<DesempenhoEstudanteResponse> individuais =
            estudantes.stream()
                .sorted(Comparator.comparing(
                    (Estudante e) -> e.nome,
                    Comparator.nullsLast(
                        String.CASE_INSENSITIVE_ORDER
                    )
                ))
                .map(estudante -> {

                    List<Avaliacao> notas =
                        porEstudante.getOrDefault(
                            estudante.id,
                            List.of()
                        );

                    Avaliacao selecionada = criterioNota
                        .selecionar(notas)
                        .orElse(null);

                    long quantidade = quantidadePorEstudante
                        .getOrDefault(estudante.id, 0L);

                    if (selecionada == null) {
                        return new DesempenhoEstudanteResponse(
                            estudante.id,
                            estudante.nome,
                            quantidade,
                            null,
                            null,
                            null,
                            null,
                            null
                        );
                    }

                    return new DesempenhoEstudanteResponse(
                        estudante.id,
                        estudante.nome,
                        quantidade,
                        selecionada.submissao.id,
                        selecionada.submissao.versao,
                        selecionada.nota,
                        selecionada.evidencias,
                        selecionada.justificativa
                    );
                })
                .toList();

        
        DoubleSummaryStatistics estatisticas = individuais
            .stream()
            .map(DesempenhoEstudanteResponse::nota)
            .filter(Objects::nonNull)
            .mapToDouble(Double::doubleValue)
            .summaryStatistics();

        boolean possuiNotas =
            estatisticas.getCount() > 0;

        Double media = possuiNotas
            ? estatisticas.getAverage()
            : null;

        Double maiorNota = possuiNotas
            ? estatisticas.getMax()
            : null;

        Double menorNota = possuiNotas
            ? estatisticas.getMin()
            : null;

        return new DesempenhoAtividadeResponse(
            atividade.id,
            atividade.titulo,
            quantidadeEstudantes,
            estudantesComSubmissao,
            avaliacoesConcluidas,
            media,
            maiorNota,
            menorNota,
            individuais
        );
    }

    
    @Transactional(readOnly = true)
    public DesempenhoEstudanteResponse consultarDesempenhoEstudante(
            Long atividadeId,
            Long estudanteId,
            Long professorId) {

        DesempenhoAtividadeResponse desempenho =
            consultarDesempenhoAtividade(
                atividadeId,
                professorId
            );

        return desempenho.estudantes()
            .stream()
            .filter(e -> e.estudanteId()
                .equals(estudanteId))
            .findFirst()
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Estudante não encontrado na turma"
                )
            );
    }

    
    private Atividade verificarAcesso(
            Long atividadeId,
            Long professorId) {

        Atividade atividade = atividades
            .findById(atividadeId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Atividade não encontrada"
                )
            );

        if (!atividade.turma.professorResponsavel.id
                .equals(professorId)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Professor não é responsável pela turma"
            );
        }

        if (atividade.status != StatusAtividade.CONCLUIDA) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A atividade ainda não foi concluída"
            );
        }

        return atividade;
    }
}
