
package plataforma.repositorio;

import plataforma.entidades.ResultadoTentativaLLM;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ResultadoTentativaLLMRepository
        extends JpaRepository<ResultadoTentativaLLM, Long> {

    List<ResultadoTentativaLLM>
        findBySubmissaoIdOrderByNumeroTentativaAsc(
            Long submissaoId
        );

    boolean existsByLlmId(Long llmId);

    @Query("""
        SELECT COALESCE(MAX(r.numeroTentativa), 0)
        FROM ResultadoTentativaLLM r
        WHERE r.submissao.id = :submissaoId
    """)
    Integer buscarUltimaTentativa(
        @Param("submissaoId") Long submissaoId
    );
}

