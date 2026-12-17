package plataforma.controler;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import plataforma.dto.DesempenhoTurmaResponse;
import plataforma.service.DesempenhoTurmaService;

/**
 * Endpoints da US16. A identidade é obtida da sessão/autenticação,
 * sem aceitar um estudanteId informado pelo cliente.
 */
@RestController
@RequestMapping("/v1/turmas/{turmaId}/desempenho")
public class DesempenhoTurmaController {

    private final DesempenhoTurmaService service;

    public DesempenhoTurmaController(DesempenhoTurmaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<DesempenhoTurmaResponse> consultar(
            @PathVariable Long turmaId,
            Principal principal) {
        return ResponseEntity.ok(service.consultar(turmaId, principal));
    }
}