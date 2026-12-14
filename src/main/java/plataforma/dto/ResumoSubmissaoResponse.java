
package plataforma.dto;

import plataforma.entidades.Submissao;
import plataforma.enums.StatusSubmissao;

import java.time.LocalDateTime;

public record ResumoSubmissaoResponse(
        Long id,
        Long atividadeId,
        String atividadeTitulo,
        Long turmaId,
        String turmaNome,
        LocalDateTime dataHora,
        Integer versao,
        StatusSubmissao status,
        Double nota
) {

    public static ResumoSubmissaoResponse from(
            Submissao s,
            Double nota) {

        return new ResumoSubmissaoResponse(
            s.id,
            s.atividade.id,
            s.atividade.titulo,
            s.atividade.turma.id,
            s.atividade.turma.nome,
            s.dataHora,
            s.versao,
            s.status,
            nota
        );
    }
}
