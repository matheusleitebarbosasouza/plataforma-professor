
package plataforma.dto;

import plataforma.entidades.Submissao;
import plataforma.enums.StatusSubmissao;

import java.time.LocalDateTime;

public record SubmissaoProfessorResponse(
        Long id,
        Long estudanteId,
        String estudanteNome,
        String matricula,
        Long atividadeId,
        String atividadeTitulo,
        LocalDateTime dataHora,
        Integer versao,
        StatusSubmissao status,
        Double nota
) {

    public static SubmissaoProfessorResponse from(
            Submissao s,
            Double nota) {

        return new SubmissaoProfessorResponse(
            s.id,
            s.estudante.id,
            s.estudante.nome,
            s.estudante.matricula,
            s.atividade.id,
            s.atividade.titulo,
            s.dataHora,
            s.versao,
            s.status,
            nota
        );
    }
}


