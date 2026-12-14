package plataforma.controler;

import plataforma.dto.NotificacaoResponse;
import plataforma.service.NotificacaoService;
import plataforma.exception.AcessoNegadoException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/v1/notificacoes")
public class NotificacaoController {
    private final NotificacaoService service;

    public NotificacaoController(NotificacaoService service) { this.service = service; }

    @GetMapping("/minhas")
    public ResponseEntity<List<NotificacaoResponse>> minhas(
            @RequestHeader("X-Estudante-Id") Long estudanteId) {
        if (estudanteId == null) throw new AcessoNegadoException("Identidade do estudante não informada.");
        return ResponseEntity.ok(service.listarDoEstudante(estudanteId).stream()
            .map(NotificacaoResponse::from).toList());
    }
}
