package plataforma.dto;

import plataforma.enums.StatusSubmissao;

/**
 * Situação do estudante em uma atividade específica da turma.
 * A situação é null quando ainda não existe submissão.
 */
public record DesempenhoAtividadeTurmaResponse(
        Long atividadeId,
        String atividadeTitulo,
        long quantidadeSubmissoes,
        StatusSubmissao situacaoUltimaSubmissao,
        Double nota
) {
}