package plataforma.controler;

import plataforma.dto.RankingResponse;
import plataforma.service.RankingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Endpoints da US17 para consulta de ranking por turma ou atividade.
 */
@RestController
public class RankingController {

    private final RankingService service;

    public RankingController(RankingService service) {
        this.service = service;
    }

    @GetMapping("/v1/turmas/{turmaId}/ranking")
    public ResponseEntity<RankingResponse> consultarRankingTurma(
            @PathVariable Long turmaId,
            Principal principal) {
        return ResponseEntity.ok(
            service.consultarRankingTurma(turmaId, principal)
        );
    }

    @GetMapping("/v1/atividades/{atividadeId}/ranking")
    public ResponseEntity<RankingResponse> consultarRankingAtividade(
            @PathVariable Long atividadeId,
            Principal principal) {
        return ResponseEntity.ok(
            service.consultarRankingAtividade(atividadeId, principal)
        );
    }
}
