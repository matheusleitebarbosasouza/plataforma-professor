package plataforma.dto;

import plataforma.entidades.Avaliacao;
import plataforma.enums.StatusSubmissao;
import java.time.LocalDateTime;
import java.util.List;

public record AvaliacaoResponse(
        Long id,
        Long submissaoId,
        StatusSubmissao situacao,
        Double nota,
        String justificativa,
        String evidencias,
        LocalDateTime dataHora,
        List<ResultadoLLMResponse> resultados
) {
    public static AvaliacaoResponse from(Avaliacao a) {
        return new AvaliacaoResponse(
            a.id,
            a.submissao.id,
            a.submissao.status,
            a.nota,
            a.justificativa,
            a.evidencias,
            a.dataHora,
            a.resultados.stream().map(ResultadoLLMResponse::from).toList()
        );
    }
}
