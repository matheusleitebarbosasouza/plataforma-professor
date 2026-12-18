
package plataforma.controller;

import plataforma.service.ExportacaoService;
import plataforma.service.ProfessorAutenticadoService;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.Principal;

@RestController
@RequestMapping("/v1/exportacoes")
public class ExportacaoController {

    private final ExportacaoService service;
    private final ProfessorAutenticadoService professores;

    public ExportacaoController(
            ExportacaoService service,
            ProfessorAutenticadoService professores) {

        this.service = service;
        this.professores = professores;
    }

    
    @GetMapping("/atividades/{atividadeId}")
    public ResponseEntity<byte[]> exportarAtividade(
            @PathVariable Long atividadeId,
            Principal principal) {

        Long professorId =
            professores.obterId(principal);

        byte[] arquivo = service.exportarAtividade(
            atividadeId,
            professorId
        );

        return retornarArquivo(
            arquivo,
            "atividade-" + atividadeId + ".csv"
        );
    }

    
    @GetMapping("/turmas/{turmaId}")
    public ResponseEntity<byte[]> exportarTurma(
            @PathVariable Long turmaId,
            Principal principal) {

        Long professorId =
            professores.obterId(principal);

        byte[] arquivo = service.exportarTurma(
            turmaId,
            professorId
        );

        return retornarArquivo(
            arquivo,
            "turma-" + turmaId + ".csv"
        );
    }

    
    private ResponseEntity<byte[]> retornarArquivo(
            byte[] arquivo,
            String nomeArquivo) {

        ContentDisposition disposition =
            ContentDisposition.attachment()
                .filename(
                    nomeArquivo,
                    StandardCharsets.UTF_8
                )
                .build();

        return ResponseEntity
            .status(HttpStatus.OK)
            .contentType(
                MediaType.parseMediaType(
                    "text/csv;charset=UTF-8"
                )
            )
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                disposition.toString()
            )
            .contentLength(arquivo.length)
            .body(arquivo);
    }
}
