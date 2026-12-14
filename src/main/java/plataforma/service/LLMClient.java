
package plataforma.service;

import plataforma.dto.ResultadoAnaliseLLM;
import plataforma.entidades.Llm;

public interface LLMClient {
    ResultadoAnaliseLLM analisar(Llm llm, String prompt);
}
