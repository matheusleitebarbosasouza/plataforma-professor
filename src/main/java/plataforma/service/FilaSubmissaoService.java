package plataforma.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;
import plataforma.repositorio.SubmissaoRepository;
import plataforma.enums.StatusSubmissao;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class FilaSubmissaoService {
    private final BlockingQueue<Long> fila = new LinkedBlockingQueue<>();
    private final Set<Long> enfileiradas = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final StatusSubmissaoService statusService;
    private final SubmissaoRepository submissoes;

    public FilaSubmissaoService(StatusSubmissaoService statusService, SubmissaoRepository submissoes) {
        this.statusService = statusService;
        this.submissoes = submissoes;
    }

    /** Reconstrói a fila a partir do estado persistido após uma reinicialização. */
    @PostConstruct
    public void recuperarFila() {
        // Uma submissão que estava PROCESSANDO quando o processo caiu passa a Falha,
        // permitindo que o estudante solicite novo processamento.
        submissoes.findByStatus(StatusSubmissao.PROCESSANDO)
            .forEach(s -> statusService.alterar(s.id, StatusSubmissao.FALHA));

        // Itens EM_FILA permanecem no mesmo registro e voltam para a fila em memória.
        submissoes.findByStatus(StatusSubmissao.EM_FILA).forEach(s -> {
            if (enfileiradas.add(s.id)) fila.add(s.id);
        });
    }

    public synchronized void enfileirar(Long submissaoId) {
        if (enfileiradas.contains(submissaoId)) {
            throw new IllegalStateException("A submissão já está na fila de processamento.");
        }
        statusService.alterar(submissaoId, StatusSubmissao.EM_FILA);
        enfileiradas.add(submissaoId);
        fila.add(submissaoId);
    }

    public Long retirar() throws InterruptedException {
        Long id = fila.take();
        enfileiradas.remove(id);
        return id;
    }
}
