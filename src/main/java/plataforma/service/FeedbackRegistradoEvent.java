
package plataforma.service;

public record FeedbackRegistradoEvent(
    Long feedbackId,
    Long professorId,
    Long avaliacaoId
) {}

