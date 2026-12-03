package plataforma.service;

import plataforma.enums.StatusSubmissao;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class ProcessamentoService {
    private final FilaSubmissaoService fila;
    private final StatusSubmissaoService statusService;
    private final AvaliacaoService avaliacaoService;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ProcessamentoService(FilaSubmissaoService fila, StatusSubmissaoService statusService,
                                AvaliacaoService avaliacaoService) {
        this.fila = fila;
        this.statusService = statusService;
        this.avaliacaoService = avaliacaoService;
    }

    @PostConstruct
    public void iniciar() {
        executor.submit(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                Long submissaoId = null;
                try {
                    submissaoId = fila.retirar();
                    statusService.alterar(submissaoId, StatusSubmissao.PROCESSANDO);
                    avaliacaoService.avaliar(submissaoId);
                    statusService.alterar(submissaoId, StatusSubmissao.CONCLUIDA);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    System.err.println("Erro ao processar submissão " + submissaoId + ": " + e.getMessage());
                    if (submissaoId != null) {
                        try {
                            statusService.alterar(submissaoId, StatusSubmissao.FALHA);
                        } catch (Exception erroStatus) {
                            System.err.println("Não foi possível registrar a falha: " + erroStatus.getMessage());
                        }
                    }
                }
            }
        });
    }

    @PreDestroy
    public void encerrar() { executor.shutdownNow(); }
}
