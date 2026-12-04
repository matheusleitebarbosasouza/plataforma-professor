

package plataforma.repositorio;

import plataforma.entidades.Submissao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface SubmissaoRepository
        extends JpaRepository<Submissao, Long> {

    // US8 - Encontrar a última versão
    Optional<Submissao>
        findFirstByEstudanteIdAndAtividadeIdOrderByVersaoDesc(
            Long estudanteId,
            Long atividadeId
        );

    // US8 - Listar versões de uma atividade
    List<Submissao>
        findByEstudanteIdAndAtividadeIdOrderByVersaoDesc(
            Long estudanteId,
            Long atividadeId
        );

    
    @EntityGraph(attributePaths = {
        "atividade",
        "atividade.turma"
    })
    List<Submissao> findByEstudanteIdOrderByDataHoraDesc(
        Long estudanteId
    );

    
    @EntityGraph(attributePaths = {
        "atividade",
        "atividade.turma"
    })
    Optional<Submissao> findByIdAndEstudanteId(
        Long id,
        Long estudanteId
    );
}
