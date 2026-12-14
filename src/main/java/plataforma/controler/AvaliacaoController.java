package plataforma.controler;

import plataforma.dto.AvaliacaoResponse;
import plataforma.service.AvaliacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/avaliacoes")
public class AvaliacaoController {
    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    // US11: a identidade do estudante deve ser fornecida pelo mecanismo de autenticação da aplicação.
    @GetMapping("/submissao/{submissaoId}")
    public ResponseEntity<AvaliacaoResponse> consultarResultado(
            @PathVariable Long submissaoId,
            @RequestHeader("X-Estudante-Id") Long estudanteId) {
        return ResponseEntity.ok(AvaliacaoResponse.from(
            service.consultarResultado(submissaoId, estudanteId)
        ));
    }
}