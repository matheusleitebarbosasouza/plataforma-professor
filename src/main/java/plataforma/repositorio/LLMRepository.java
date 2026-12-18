
package plataforma.service;

import plataforma.dto.*;
import plataforma.entidades.LLM;
import plataforma.repositorio.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LLMService {

    private final LLMRepository modelos;
    private final AtividadeRepository atividades;
    private final ResultadoLLMRepository resultados;
    private final CriptografiaService criptografia;

    public LLMService(
            LLMRepository modelos,
            AtividadeRepository atividades,
            ResultadoLLMRepository resultados,
            CriptografiaService criptografia) {

        this.modelos = modelos;
        this.atividades = atividades;
        this.resultados = resultados;
        this.criptografia = criptografia;
    }

    @Transactional
    public LLMResponse criar(LLMRequest request) {

        validarUrl(request.urlApi());

        LLM llm = new LLM();

        llm.nomeModelo = request.nomeModelo().trim();
        llm.urlApi = request.urlApi().trim();
        llm.chaveApiCriptografada =
            criptografia.criptografar(request.chaveApi());

        return LLMResponse.from(modelos.save(llm));
    }

    @Transactional(readOnly = true)
    public List<LLMResponse> listar() {

        return modelos.findAll()
            .stream()
            .map(LLMResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public LLMResponse buscar(Long id) {

        return LLMResponse.from(buscarEntidade(id));
    }

    @Transactional
    public LLMResponse editar(
            Long id,
            LLMUpdateRequest request) {

        LLM llm = buscarEntidade(id);

        validarUrl(request.urlApi());

        llm.nomeModelo = request.nomeModelo().trim();
        llm.urlApi = request.urlApi().trim();

        if (request.chaveApi() != null &&
            !request.chaveApi().isBlank()) {

            llm.chaveApiCriptografada =
                criptografia.criptografar(request.chaveApi());
        }

        return LLMResponse.from(modelos.save(llm));
    }

    @Transactional
    public void remover(Long id) {

        LLM llm = buscarEntidade(id);

        boolean usadoComoPadrao =
            atividades.existsByLlmPadraoId(id);

        boolean usadoComoAdicional =
            atividades.contarUsoComoAdicional(id) > 0;

        boolean possuiResultados =
            resultados.existsByLlmId(id);

        if (usadoComoPadrao ||
            usadoComoAdicional ||
            possuiResultados) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "LLM possui vínculos com atividades ou avaliações"
            );
        }

        modelos.delete(llm);
    }

    private LLM buscarEntidade(Long id) {

        return modelos.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "LLM não encontrado"
                )
            );
    }

    private void validarUrl(String url) {

        if (!"https://api.x.ai/v1/responses"
                .equals(url.trim())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Esta implementação suporta apenas "
                + "https://api.x.ai/v1/responses"
            );
        }
    }
}
