
package plataforma.dto;

import java.util.List;

public record ConfiguracaoLLMResponse(
    Long atividadeId,
    LLMResponse llmPadrao,
    List<LLMResponse> llmsAdicionais
) {}
