
package plataforma.repositorio;

import plataforma.entidades.Submissao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubmissaoRepository
        extends JpaRepository<Submissao, Long>,
                JpaSpecificationExecutor<Submissao> {

    
    @EntityGraph(attributePaths = {
    "atividade",
    "atividade.problema",
    "atividade.estrategia",
    "atividade.llmPadrao",
    "atividade.llmsAdicionais"
        })
        @Query("""
            SELECT s FROM Submissao s
            WHERE s.id = :id
        """)
        Optional<Submissao> buscarParaAvaliacao(
            @Param("id") Long id
        );
    Optional<Submissao>
        findFirstByEstudanteIdAndAtividadeIdOrderByVersaoDesc(
            Long estudanteId, Long atividadeId
        );

    List<Submissao>
        findByEstudanteIdAndAtividadeIdOrderByVersaoDesc(
            Long estudanteId, Long atividadeId
        );

    
    List<Submissao> findByEstudanteIdOrderByDataHoraDesc(
        Long estudanteId
    );

    Optional<Submissao> findByIdAndEstudanteId(
        Long id, Long estudanteId
    );

    
    Optional<Submissao> findByIdAndAtividadeId(
        Long id, Long atividadeId
    );

        List<Submissao> findByAtividadeIdOrderByDataHoraDesc(
            Long atividadeId
);
import plataforma.enums.StatusSubmissao;
import java.util.List;
import java.util.Optional;

public interface SubmissaoRepository extends JpaRepository<Submissao, Long> {
    Optional<Submissao> findFirstByEstudanteIdAndAtividadeIdOrderByVersaoDesc(Long estudanteId, Long atividadeId);
    List<Submissao> findByEstudanteIdAndAtividadeIdOrderByVersaoDesc(Long estudanteId, Long atividadeId);
    List<Submissao> findByStatus(StatusSubmissao status);
}

