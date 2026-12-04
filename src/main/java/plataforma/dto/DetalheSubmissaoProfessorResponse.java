
package plataforma.dto;

public record DetalheSubmissaoProfessorResponse(
        SubmissaoProfessorResponse submissao,
        String codigoFonte,
        AvaliacaoResponse avaliacao
) {
}


