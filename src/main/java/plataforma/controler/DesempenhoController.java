
package plataforma.controller;

import plataforma.dto.DesempenhoAtividadeResponse;
import plataforma.dto.DesempenhoEstudanteResponse;
import plataforma.service.DesempenhoService;
import plataforma.service.ProfessorAutenticadoService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/v1/atividades/{atividadeId}/desempenho")
public class DesempenhoController {

    private final DesempenhoService service;
    private final ProfessorAutenticadoService professorAutenticado;

    public DesempenhoController(
            DesempenhoService service,
            ProfessorAutenticadoService professorAutenticado) {

        this.service = service;
        this.professorAutenticado = professorAutenticado;
    }

    
    @GetMapping
    public ResponseEntity<DesempenhoAtividadeResponse>
            consultarDesempenho(
                @PathVariable Long atividadeId,
                Principal principal) {

        Long professorId =
            professorAutenticado.obterId(principal);

        return ResponseEntity.ok(
            service.consultarDesempenhoAtividade(
                atividadeId,
                professorId
            )
        );
    }

    
    @GetMapping("/estudantes/{estudanteId}")
    public ResponseEntity<DesempenhoEstudanteResponse>
            consultarDesempenhoEstudante(
                @PathVariable Long atividadeId,
                @PathVariable Long estudanteId,
                Principal principal) {

        Long professorId =
            professorAutenticado.obterId(principal);

        return ResponseEntity.ok(
            service.consultarDesempenhoEstudante(
                atividadeId,
                estudanteId,
                professorId
            )
        );
    }
}
