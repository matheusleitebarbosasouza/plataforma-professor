package plataforma.dto;

import java.util.List;

/**
 * Resultado de um ranking de turma ou de atividade.
 */
public record RankingResponse(
        String tipoRanking,
        Long turmaId,
        String turmaNome,
        Long atividadeId,
        String atividadeTitulo,
        String criterioPontuacao,
        List<PosicaoRankingResponse> ranking
) {
}