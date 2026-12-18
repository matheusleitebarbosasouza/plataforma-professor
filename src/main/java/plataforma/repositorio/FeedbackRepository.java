
package plataforma.repositorio;

import plataforma.entidades.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository
        extends JpaRepository<Feedback, Long> {

    
    List<Feedback> findByEstudanteIdOrderByDataHoraDesc(
        Long estudanteId
    );

    
    List<Feedback>
        findByAvaliacaoIdAndEstudanteIdOrderByDataHoraDesc(
            Long avaliacaoId,
            Long estudanteId
        );

    
    Optional<Feedback> findByIdAndEstudanteId(
        Long feedbackId,
        Long estudanteId
    );

    
    List<Feedback>
        findByAvaliacaoSubmissaoAtividadeTurmaIdOrderByDataHoraDesc(
            Long turmaId
        );
}
