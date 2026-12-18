package plataforma.service;

import plataforma.dto.ResultadoAnaliseLLM;
import plataforma.entidades.ResultadoTentativaLLM;
import plataforma.enums.StatusResultadoLLM;
import plataforma.repositorio.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RegistroResultadoLLMService {

    private final ResultadoTentativaLLMRepository resultados;
    private final SubmissaoRepository submissoes;
    private final LLMRepository modelos;

    public RegistroResultadoLLMService(
            ResultadoTentativaLLMRepository resultados,
            SubmissaoRepository submissoes,
            LLMRepository modelos) {

        this.resultados = resultados;
        this.submissoes = submissoes;
        this.modelos = modelos;
    }

    @Transactional(readOnly = true)
    public int proximaTentativa(Long submissaoId) {

        return resultados.buscarUltimaTentativa(
            submissaoId
        ) + 1;
    }

    @Transactional(
        propagation = Propagation.REQUIRES_NEW
    )
    public void registrarSucesso(
            Long submissaoId,
            Long llmId,
            int numeroTentativa,
            ResultadoAnaliseLLM resposta) {

        ResultadoTentativaLLM registro =
            criarRegistro(
                submissaoId,
                llmId,
                numeroTentativa
            );

        registro.status = StatusResultadoLLM.SUCESSO;
        registro.nota = resposta.nota();
        registro.evidencias = resposta.evidencias();
        registro.justificativa = resposta.justificativa();

        resultados.save(registro);
    }

    @Transactional(
        propagation = Propagation.REQUIRES_NEW
    )
    public void registrarFalha(
            Long submissaoId,
            Long llmId,
            int numeroTentativa,
            String mensagem) {

        ResultadoTentativaLLM registro =
            criarRegistro(
                submissaoId,
                llmId,
                numeroTentativa
            );

        registro.status = StatusResultadoLLM.FALHA;
        registro.mensagemErro = mensagem;

        resultados.save(registro);
    }

    private ResultadoTentativaLLM criarRegistro(
            Long submissaoId,
            Long llmId,
            int numeroTentativa) {

        ResultadoTentativaLLM registro =
            new ResultadoTentativaLLM();

        registro.submissao =
            submissoes.getReferenceById(submissaoId);

        registro.llm =
            modelos.getReferenceById(llmId);

        registro.numeroTentativa = numeroTentativa;
        registro.dataHora = LocalDateTime.now();

        return registro;
    }
}
