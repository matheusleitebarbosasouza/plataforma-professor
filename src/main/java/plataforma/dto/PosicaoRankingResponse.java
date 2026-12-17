package plataforma.dto;

/**
 * Uma linha do ranking. Empates recebem a mesma posição.
 */
public record PosicaoRankingResponse(
        int posicao,
        Long estudanteId,
        String estudanteNome,
        Double pontuacao,
        long quantidadeAtividadesAvaliadas
) {
}
