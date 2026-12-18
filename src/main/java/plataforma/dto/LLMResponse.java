package plataforma.dto;

import plataforma.entidades.LLM;

public record LLMResponse(
        Long id,
        String nomeModelo,
        String urlApi
) {
    public static LLMResponse from(LLM llm) {
        return new LLMResponse(
            llm.id,
            llm.nomeModelo,
            llm.urlApi
        );
    }
}
