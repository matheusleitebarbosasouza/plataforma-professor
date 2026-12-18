package plataforma.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import plataforma.entidades.Atividade;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {
    boolean existsByProblemaId(Long problemaId);
    boolean existsByEstrategiaId(Long estrategiaId);
    boolean existsByLlmPadraoId(Long llmId);
    @Query("""
    SELECT COUNT(a)
    FROM Atividade a
    JOIN a.llmsAdicionais llm
    WHERE llm.id = :llmId
    """)
    long contarUsoComoAdicional(@Param("llmId") Long llmId);
}
