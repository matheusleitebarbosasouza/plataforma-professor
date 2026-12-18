
package plataforma.controller;

import plataforma.dto.ConfiguracaoLLMResponse;
import plataforma.service.AtividadeLLMService;
import plataforma.service.ProfessorAutenticadoService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/v1/atividades/{atividadeId}/llms")
public class AtividadeLLMController {

    private final AtividadeLLMService service;
    private final ProfessorAutenticadoService professores;

    public AtividadeLLMController(
            AtividadeLLMService service,
            ProfessorAutenticadoService professores) {

        this.service = service;
        this.professores = professores;
    }

    @GetMapping
    public ResponseEntity<ConfiguracaoLLMResponse> consultar(
            @PathVariable Long atividadeId,
            Principal principal) {

        Long professorId = professores.obterId(principal);

        return ResponseEntity.ok(
            service.consultar(atividadeId, professorId)
        );
    }

    @PostMapping("/{llmId}")
    public ResponseEntity<ConfiguracaoLLMResponse> adicionar(
            @PathVariable Long atividadeId,
            @PathVariable Long llmId,
            Principal principal) {

        Long professorId = professores.obterId(principal);

        return ResponseEntity.ok(
            service.adicionar(
                atividadeId,
                llmId,
                professorId
            )
        );
    }

    @DeleteMapping("/{llmId}")
    public ResponseEntity<Void> remover(
            @PathVariable Long atividadeId,
            @PathVariable Long llmId,
            Principal principal) {

        Long professorId = professores.obterId(principal);

        service.remover(
            atividadeId,
            llmId,
            professorId
        );

        return ResponseEntity.noContent().build();
    }
}
