package plataforma.service;

import plataforma.entidades.Notificacao;
import plataforma.entidades.Submissao;
import plataforma.enums.StatusSubmissao;
import plataforma.repositorio.NotificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacaoService {
    private final NotificacaoRepository repo;

    public NotificacaoService(NotificacaoRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void notificar(Submissao submissao, StatusSubmissao status) {
        Notificacao notificacao = new Notificacao();
        notificacao.estudante = submissao.estudante;
        notificacao.submissao = submissao;
        notificacao.status = status;
        notificacao.dataHora = LocalDateTime.now();
        notificacao.mensagem = switch (status) {
            case SUBMETIDA -> "Sua submissão " + submissao.id + " foi recebida.";
            case EM_FILA -> "Sua submissão " + submissao.id + " está na fila para avaliação.";
            case PROCESSANDO -> "A avaliação da submissão " + submissao.id + " está em processamento.";
            case CONCLUIDA -> "O resultado da avaliação da submissão " + submissao.id + " está disponível para consulta.";
            case FALHA -> "O processamento da submissão " + submissao.id + " falhou. Você pode solicitar o reprocessamento.";
        };
        repo.save(notificacao);
    }

    @Transactional(readOnly = true)
    public List<Notificacao> listarDoEstudante(Long estudanteId) {
        return repo.findByEstudanteIdOrderByDataHoraDesc(estudanteId);
    }
}