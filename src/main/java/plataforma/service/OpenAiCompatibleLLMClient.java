package plataforma.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import plataforma.dto.ResultadoAnaliseLLM;
import plataforma.entidades.Llm;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

/** Cliente para endpoints compatíveis com a API Chat Completions. */
@Component
public class OpenAiCompatibleLLMClient implements LLMClient {
    private final RestClient restClient = RestClient.create();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public ResultadoAnaliseLLM analisar(Llm llm, String prompt) {
        if (llm.urlApi == null || llm.urlApi.isBlank()) {
            throw new IllegalStateException("URL da API do modelo não configurada.");
        }
        if (llm.chaveAcesso == null || llm.chaveAcesso.isBlank()) {
            throw new IllegalStateException("Chave de acesso do modelo não configurada.");
        }

        Map<String, Object> body = Map.of(
            "model", llm.nomeModelo,
            "temperature", 0,
            "response_format", Map.of("type", "json_object"),
            "messages", List.of(
                Map.of("role", "system", "content",
                    "Avalie o código conforme o prompt. Retorne somente JSON válido com os campos nota (número de 0 a 10), evidencias (texto) e justificativa (texto)."),
                Map.of("role", "user", "content", prompt)
            )
        );

        JsonNode response = restClient.post()
            .uri(llm.urlApi)
            .header("Authorization", "Bearer " + llm.chaveAcesso)
            .header("Content-Type", "application/json")
            .body(body)
            .retrieve()
            .body(JsonNode.class);

        JsonNode content = response == null ? null : response.path("choices").path(0).path("message").path("content");
        if (content == null || content.isMissingNode() || !content.isTextual()) {
            throw new IllegalStateException("Resposta da API de IA não contém choices[0].message.content.");
        }
        try {
            return mapper.readValue(content.asText(), ResultadoAnaliseLLM.class);
        } catch (Exception e) {
            throw new IllegalStateException("A API de IA retornou conteúdo que não corresponde ao JSON esperado.", e);
        }
    }
}