package plataforma.service;

import plataforma.dto.*;
import plataforma.entidades.LLM;
import plataforma.repositorio.LLMRepository;
import plataforma.repositorio.AtividadeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LLMService {

    private final LLMRepository repository;
    private final AtividadeRepository atividades;
    private final CriptografiaService criptografia;

    public LLMService(
            LLMRepository repository,
            AtividadeRepository atividades,
            CriptografiaService criptografia) {

        this.repository = repository;
        this.atividades = atividades;
        this.criptografia = criptografia;
    }

    @Transactional
    public LLMResponse criar(LLMRequest request) {

        LLM llm = new LLM();

        llm.nomeModelo = request.nomeModelo();
        llm.urlApi = request.urlApi();
        llm.chaveApiCriptografada =
            criptografia.criptografar(request.chaveApi());

        return LLMResponse.from(repository.save(llm));
    }

    @Transactional(readOnly = true)
    public List<LLMResponse> listar() {

        return repository.findAll()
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
            LLMRequest request) {

        LLM llm = buscarEntidade(id);

        llm.nomeModelo = request.nomeModelo();
        llm.urlApi = request.urlApi();
        llm.chaveApiCriptografada =
            criptografia.criptografar(request.chaveApi());

        return LLMResponse.from(repository.save(llm));
    }

    @Transactional
    public void remover(Long id) {

        LLM llm = buscarEntidade(id);

        if (atividades.existsByLlmPadraoId(id) ||
            atividades.contarUsoComoAdicional(id) > 0) {

            throw new IllegalStateException(
                "LLM está associado a uma atividade"
            );
        }

        repository.delete(llm);
    }

    private LLM buscarEntidade(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "LLM não encontrado"
                )
            );
    }
}
