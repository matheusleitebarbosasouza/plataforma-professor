
package plataforma.dto;

import java.util.List;

public record DesempenhoAtividadeResponse(
        Long atividadeId,
        String atividadeTitulo,
        int quantidadeEstudantes,
        long estudantesComSubmissao,
        long avaliacoesConcluidas,
        Double mediaNotas,
        Double maiorNota,
        Double menorNota,
        List<DesempenhoEstudanteResponse> estudantes
) {
}
