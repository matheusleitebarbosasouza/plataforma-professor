
package plataforma.dto;

public record DetalheSubmissaoResponse(
        ResumoSubmissaoResponse submissao,
        String codigoFonte,
        AvaliacaoResponse avaliacao
) {
}
