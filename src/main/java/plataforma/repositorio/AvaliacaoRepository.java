
package plataforma.repositorio;

import java.util.Optional;
import java.util.List;
import plataforma.entidades.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AvaliacaoRepository
        extends JpaRepository<Avaliacao, Long> {

    
        Optional<Avaliacao> findBySubmissaoId(Long submissaoId);
        
        List<Avaliacao> findBySubmissaoIdIn(
            List<Long> submissaoIds
        );
        

    @EntityGraph(attributePaths = {"resultados", "resultados.llm", "submissao"})
    @Query("select a from Avaliacao a where a.submissao.id = :submissaoId")
    Optional<Avaliacao> carregarComResultadosPorSubmissaoId(@Param("submissaoId") Long submissaoId);

    boolean existsBySubmissaoId(Long submissaoId);
}
