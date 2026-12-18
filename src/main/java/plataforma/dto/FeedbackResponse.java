
package plataforma.dto;

import plataforma.entidades.Feedback;
import java.time.LocalDateTime;

public record FeedbackResponse(
        Long id,
        Long avaliacaoId,
        Long submissaoId,
        Long estudanteId,
        String estudanteNome,
        String comentario,
        Boolean concorda,
        LocalDateTime dataHora
) {

    public static FeedbackResponse from(Feedback feedback) {

        return new FeedbackResponse(
            feedback.id,
            feedback.avaliacao.id,
            feedback.avaliacao.submissao.id,
            feedback.estudante.id,
            feedback.estudante.nome,
            feedback.comentario,
            feedback.concorda,
            feedback.dataHora
        );
    }
}
