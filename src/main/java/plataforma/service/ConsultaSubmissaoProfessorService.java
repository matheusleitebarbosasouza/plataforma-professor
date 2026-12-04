

package plataforma.service;

import plataforma.dto.*;
import plataforma.entidades.*;
import plataforma.enums.StatusSubmissao;
import plataforma.repositorio.*;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ConsultaSubmissaoProfessorService {

    private final SubmissaoRepository submissoes;
    private final AvaliacaoRepository avaliacoes;
    private final AtividadeRepository atividades;

    public ConsultaSubmissaoProfessorService(
            SubmissaoRepository submissoes,
            AvaliacaoRepository avaliacoes,
            AtividadeRepository atividades) {

        this.submissoes = submissoes;
        this.avaliacoes = avaliacoes;
        this.atividades = atividades;
    }

   
    @Transactional(readOnly = true)
    public List<SubmissaoProfessorResponse> listarPorAtividade(
            Long atividadeId,
            Long professorId,
            StatusSubmissao status) {

        verificarProfessor(atividadeId, professorId);

        Specification<Submissao> filtro =
            SubmissaoSpecification.porAtividade(atividadeId);

        if (status != null) {
            filtro = filtro.and(
                SubmissaoSpecification.porStatus(status)
            );
        }

        List<Submissao> lista = submissoes.findAll(
            filtro,
            Sort.by(Sort.Direction.DESC, "dataHora")
        );

        // Somente avaliações concluídas terão notas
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

                Double nota = avaliacao == null
                    ? null
                    : avaliacao.nota;

                return SubmissaoProfessorResponse.from(
                    s,
                    nota
                );
            })
            .toList();
    }

    
    @Transactional(readOnly = true)
    public DetalheSubmissaoProfessorResponse consultarDetalhes(
            Long atividadeId,
            Long submissaoId,
            Long professorId) {

        verificarProfessor(atividadeId, professorId);

        Submissao s = submissoes
            .findByIdAndAtividadeId(
                submissaoId,
                atividadeId
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Submissão não encontrada na atividade"
                )
            );

        AvaliacaoResponse resultado = null;
        Double nota = null;

        if (s.status == StatusSubmissao.CONCLUIDA) {

            Avaliacao avaliacao = avaliacoes
                .findBySubmissaoId(s.id)
                .orElse(null);

            if (avaliacao != null) {
                nota = avaliacao.nota;
                resultado = AvaliacaoResponse.from(avaliacao);
            }
        }

        SubmissaoProfessorResponse resumo =
            SubmissaoProfessorResponse.from(s, nota);

        return new DetalheSubmissaoProfessorResponse(
            resumo,
            s.codigoFonte,
            resultado
        );
    }

  
    private void verificarProfessor(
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
    }
}
