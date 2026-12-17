package plataforma.dto;

import java.util.List;

/**
 * Visão individual do desempenho do estudante em todas as atividades da turma.
 */
public record DesempenhoTurmaResponse(
        Long turmaId,
        String turmaNome,
        Long estudanteId,
        String estudanteNome,
        Double mediaNotas,
        Double maiorNota,
        Double menorNota,
        long quantidadeAtividadesAvaliadas,
        List<DesempenhoAtividadeTurmaResponse> atividades
) {
}