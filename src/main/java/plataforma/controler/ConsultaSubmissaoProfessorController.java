
package plataforma.controller;

import plataforma.dto.*;
import plataforma.enums.StatusSubmissao;
import plataforma.service.ConsultaSubmissaoProfessorService;
import plataforma.service.ProfessorAutenticadoService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/v1/atividades/{atividadeId}/submissoes")
public class ConsultaSubmissaoProfessorController {

    private final ConsultaSubmissaoProfessorService service;
    private final ProfessorAutenticadoService professorAutenticado;

    public ConsultaSubmissaoProfessorController(
            ConsultaSubmissaoProfessorService service,
            ProfessorAutenticadoService professorAutenticado) {

        this.service = service;
        this.professorAutenticado = professorAutenticado;
    }

   
    @GetMapping
    public ResponseEntity<List<SubmissaoProfessorResponse>>
            listarSubmissoes(
                @PathVariable Long atividadeId,
                @RequestParam(required = false)
                    StatusSubmissao status,
                Principal principal) {

        Long professorId =
            professorAutenticado.obterId(principal);

        return ResponseEntity.ok(
            service.listarPorAtividade(
                atividadeId,
                professorId,
                status
            )
        );
    }

    
    @GetMapping("/{submissaoId}")
    public ResponseEntity<DetalheSubmissaoProfessorResponse>
            consultarDetalhes(
                @PathVariable Long atividadeId,
                @PathVariable Long submissaoId,
                Principal principal) {

        Long professorId =
            professorAutenticado.obterId(principal);

        return ResponseEntity.ok(
            service.consultarDetalhes(
                atividadeId,
                submissaoId,
                professorId
            )
        );
    }
}


