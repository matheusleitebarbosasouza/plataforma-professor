
package plataforma.service;

import plataforma.dto.FeedbackRequest;
import plataforma.dto.FeedbackResponse;
import plataforma.entidades.Avaliacao;
import plataforma.entidades.Feedback;
import plataforma.entidades.Submissao;
import plataforma.enums.StatusSubmissao;
import plataforma.repositorio.AvaliacaoRepository;
import plataforma.repositorio.FeedbackRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbacks;
    private final AvaliacaoRepository avaliacoes;
    private final TurmaService turmas;
    private final ApplicationEventPublisher eventPublisher;

    public FeedbackService(
            FeedbackRepository feedbacks,
            AvaliacaoRepository avaliacoes,
            TurmaService turmas,
            ApplicationEventPublisher eventPublisher) {

        this.feedbacks = feedbacks;
        this.avaliacoes = avaliacoes;
        this.turmas = turmas;
        this.eventPublisher = eventPublisher;
    }

    
    @Transactional
    public FeedbackResponse criar(
            Long avaliacaoId,
            Long estudanteId,
            FeedbackRequest request) {

        Avaliacao avaliacao = buscarAvaliacaoDoEstudante(
            avaliacaoId,
            estudanteId
        );

        Submissao submissao = avaliacao.submissao;

        
        if (submissao.status != StatusSubmissao.CONCLUIDA) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A avaliação ainda não foi concluída"
            );
        }

        Feedback feedback = new Feedback();

        feedback.avaliacao = avaliacao;
        feedback.estudante = submissao.estudante;
        feedback.comentario = request.comentario().trim();
        feedback.concorda = request.concorda();

        Feedback salvo = feedbacks.saveAndFlush(feedback);

        Long professorId = submissao.atividade
            .turma.professorResponsavel.id;

        
        eventPublisher.publishEvent(
            new FeedbackRegistradoEvent(
                salvo.id,
                professorId,
                avaliacaoId
            )
        );

        return FeedbackResponse.from(salvo);
    }

    
    @Transactional(readOnly = true)
    public List<FeedbackResponse> listarMeus(
            Long estudanteId) {

        return feedbacks
            .findByEstudanteIdOrderByDataHoraDesc(estudanteId)
            .stream()
            .map(FeedbackResponse::from)
            .toList();
    }

    
    @Transactional(readOnly = true)
    public List<FeedbackResponse> listarMeusPorAvaliacao(
            Long avaliacaoId,
            Long estudanteId) {

        buscarAvaliacaoDoEstudante(
            avaliacaoId,
            estudanteId
        );

        return feedbacks
            .findByAvaliacaoIdAndEstudanteIdOrderByDataHoraDesc(
                avaliacaoId,
                estudanteId
            )
            .stream()
            .map(FeedbackResponse::from)
            .toList();
    }

    
    @Transactional(readOnly = true)
    public FeedbackResponse buscarMeu(
            Long feedbackId,
            Long estudanteId) {

        Feedback feedback = feedbacks
            .findByIdAndEstudanteId(
                feedbackId,
                estudanteId
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Feedback não encontrado"
                )
            );

        return FeedbackResponse.from(feedback);
    }

   
    @Transactional(readOnly = true)
    public List<FeedbackResponse> listarPorTurma(
            Long turmaId,
            Long professorId) {

        
        turmas.buscarDoProfessor(turmaId, professorId);

        return feedbacks
            .findByAvaliacaoSubmissaoAtividadeTurmaIdOrderByDataHoraDesc(
                turmaId
            )
            .stream()
            .map(FeedbackResponse::from)
            .toList();
    }

    
    private Avaliacao buscarAvaliacaoDoEstudante(
            Long avaliacaoId,
            Long estudanteId) {

        Avaliacao avaliacao = avaliacoes
            .findById(avaliacaoId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Avaliação não encontrada"
                )
            );

        if (!avaliacao.submissao.estudante.id
                .equals(estudanteId)) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Avaliação não encontrada"
            );
        }

        return avaliacao;
    }
}

