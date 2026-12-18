
package plataforma.dto;

import jakarta.validation.constraints.NotBlank;

public record LLMRequest(
        @NotBlank String nomeModelo,
        @NotBlank String urlApi,
        @NotBlank String chaveApi
) {
}
