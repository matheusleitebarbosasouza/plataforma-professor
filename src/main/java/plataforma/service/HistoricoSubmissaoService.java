

package plataforma.service;

import plataforma.dto.*;
import plataforma.entidades.Avaliacao;
import plataforma.entidades.Submissao;
import plataforma.enums.StatusSubmissao;
import plataforma.repositorio.AvaliacaoRepository;
import plataforma.repositorio.SubmissaoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class HistoricoSubmissaoService {

    private final SubmissaoRepository submissoes;
    private final AvaliacaoRepository avaliacoes;

    public HistoricoSubmissaoService(
            SubmissaoRepository submissoes,
            AvaliacaoRepository avaliacoes) {

        this.submissoes = submissoes;
        this.avaliacoes = avaliacoes;
    }

    
    @Transactional(readOnly = true)
    public List<ResumoSubmissaoResponse> listarHistorico(
            Long estudanteId) {

        List<Submissao> lista = submissoes
            .findByEstudanteIdOrderByDataHoraDesc(
                estudanteId
            );

        
        List<Long> idsConcluidos = lista.stream()
            .filter(s -> s.status == StatusSubmissao.CONCLUIDA)
            .map(s -> s.id)
            .toList();

        Map<Long, Avaliacao> mapaAvaliacoes;

        if (idsConcluidos.isEmpty()) {
            mapaAvaliacoes = Map.of();
        } else {
            mapaAvaliacoes = avaliacoes
                .findBySubmissaoIdIn(idsConcluidos)
                .stream()
                .collect(Collectors.toMap(
                    a -> a.submissao.id,
                    Function.identity()
                ));
        }

        return lista.stream()
            .map(s -> {

                Avaliacao avaliacao =
                    mapaAvaliacoes.get(s.id);

                Double nota = avaliacao != null
                    ? avaliacao.nota
                    : null;

                return ResumoSubmissaoResponse.from(
                    s,
                    nota
                );
            })
            .toList();
    }

   
    @Transactional(readOnly = true)
    public DetalheSubmissaoResponse consultarDetalhes(
            Long submissaoId,
            Long estudanteId) {

        Submissao submissao = submissoes
            .findByIdAndEstudanteId(
                submissaoId,
                estudanteId
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Submissão não encontrada"
                )
            );

        AvaliacaoResponse resultado = null;
        Double nota = null;

       
        if (submissao.status == StatusSubmissao.CONCLUIDA) {

            Avaliacao avaliacao = avaliacoes
                .findBySubmissaoId(submissaoId)
                .orElse(null);

            if (avaliacao != null) {
                nota = avaliacao.nota;
                resultado = AvaliacaoResponse.from(avaliacao);
            }
        }

        ResumoSubmissaoResponse resumo =
            ResumoSubmissaoResponse.from(
                submissao,
                nota
            );

        return new DetalheSubmissaoResponse(
            resumo,
            submissao.codigoFonte,
            resultado
        );
    }
}
