
package plataforma.dto;

public record DesempenhoEstudanteResponse(
        Long estudanteId,
        String estudanteNome,
        long quantidadeSubmissoes,
        Long submissaoId,
        Integer versao,
        Double nota,
        String evidencias,
        String justificativa
) {
}


