
package plataforma.controller;

import plataforma.dto.FeedbackRequest;
import plataforma.dto.FeedbackResponse;

import plataforma.service.FeedbackService;
import plataforma.service.EstudanteAutenticadoService;
import plataforma.service.ProfessorAutenticadoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/v1")
public class FeedbackController {

    private final FeedbackService service;
    private final EstudanteAutenticadoService estudantes;
    private final ProfessorAutenticadoService professores;

    public FeedbackController(
            FeedbackService service,
            EstudanteAutenticadoService estudantes,
            ProfessorAutenticadoService professores) {

        this.service = service;
        this.estudantes = estudantes;
        this.professores = professores;
    }

    
    @PostMapping("/avaliacoes/{avaliacaoId}/feedbacks")
    public ResponseEntity<FeedbackResponse> criar(
            @PathVariable Long avaliacaoId,
            @RequestBody @Valid FeedbackRequest request,
            Principal principal) {

        Long estudanteId =
            estudantes.obterId(principal);

        FeedbackResponse resposta = service.criar(
            avaliacaoId,
            estudanteId,
            request
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(resposta);
    }

    
    @GetMapping("/feedbacks/meus")
    public ResponseEntity<List<FeedbackResponse>> listarMeus(
            Principal principal) {

        Long estudanteId =
            estudantes.obterId(principal);

        return ResponseEntity.ok(
            service.listarMeus(estudanteId)
        );
    }

    
    @GetMapping("/feedbacks/meus/{feedbackId}")
    public ResponseEntity<FeedbackResponse> buscarMeu(
            @PathVariable Long feedbackId,
            Principal principal) {

        Long estudanteId =
            estudantes.obterId(principal);

        return ResponseEntity.ok(
            service.buscarMeu(
                feedbackId,
                estudanteId
            )
        );
    }

    
    @GetMapping("/avaliacoes/{avaliacaoId}/feedbacks/meus")
    public ResponseEntity<List<FeedbackResponse>>
            listarMeusPorAvaliacao(
                @PathVariable Long avaliacaoId,
                Principal principal) {

        Long estudanteId =
            estudantes.obterId(principal);

        return ResponseEntity.ok(
            service.listarMeusPorAvaliacao(
                avaliacaoId,
                estudanteId
            )
        );
    }

   
    @GetMapping("/turmas/{turmaId}/feedbacks")
    public ResponseEntity<List<FeedbackResponse>> listarPorTurma(
            @PathVariable Long turmaId,
            Principal principal) {

        Long professorId =
            professores.obterId(principal);

        return ResponseEntity.ok(
            service.listarPorTurma(
                turmaId,
                professorId
            )
        );
    }
}
