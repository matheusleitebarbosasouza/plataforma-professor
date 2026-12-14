
package plataforma.repositorio;

import plataforma.entidades.Submissao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SubmissaoRepository
        extends JpaRepository<Submissao, Long>,
                JpaSpecificationExecutor<Submissao> {

    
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

