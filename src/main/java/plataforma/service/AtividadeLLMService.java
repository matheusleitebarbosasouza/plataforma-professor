
package plataforma.service;

import plataforma.dto.*;
import plataforma.entidades.*;
import plataforma.repositorio.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AtividadeLLMService {

    private final AtividadeRepository atividades;
    private final LLMRepository modelos;

    public AtividadeLLMService(
            AtividadeRepository atividades,
            LLMRepository modelos) {

        this.atividades = atividades;
        this.modelos = modelos;
    }

    @Transactional(readOnly = true)
    public ConfiguracaoLLMResponse consultar(
            Long atividadeId,
            Long professorId) {

        Atividade atividade =
            buscarDoProfessor(atividadeId, professorId);

        return resposta(atividade);
    }

    @Transactional
    public ConfiguracaoLLMResponse adicionar(
            Long atividadeId,
            Long llmId,
            Long professorId) {

        Atividade atividade =
            buscarDoProfessor(atividadeId, professorId);

        LLM llm = modelos.findById(llmId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "LLM não encontrado"
                )
            );

        if (atividade.llmPadrao.id.equals(llmId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este modelo já é o LLM padrão"
            );
        }

        boolean existe = atividade.llmsAdicionais
            .stream()
            .anyMatch(m -> m.id.equals(llmId));

        if (existe) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "LLM já associado à atividade"
            );
        }

        atividade.llmsAdicionais.add(llm);

        atividades.save(atividade);

        return resposta(atividade);
    }

    @Transactional
    public void remover(
            Long atividadeId,
            Long llmId,
            Long professorId) {

        Atividade atividade =
            buscarDoProfessor(atividadeId, professorId);

        if (atividade.llmPadrao.id.equals(llmId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O LLM padrão não pode ser removido"
            );
        }

        boolean removido = atividade.llmsAdicionais
            .removeIf(llm -> llm.id.equals(llmId));

        if (!removido) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "LLM adicional não encontrado"
            );
        }

        atividades.save(atividade);
    }

    private Atividade buscarDoProfessor(
            Long atividadeId,
            Long professorId) {

        Atividade atividade = atividades.findById(atividadeId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Atividade não encontrada"
                )
            );

        if (!atividade.turma.professorResponsavel.id
                .equals(professorId)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Professor não é responsável pela turma"
            );
        }

        return atividade;
    }

    private ConfiguracaoLLMResponse resposta(
            Atividade atividade) {

        return new ConfiguracaoLLMResponse(
            atividade.id,
            LLMResponse.from(atividade.llmPadrao),
            atividade.llmsAdicionais
                .stream()
                .map(LLMResponse::from)
                .sorted((a, b) ->
                    a.id().compareTo(b.id()))
                .toList()
        );
    }
}
