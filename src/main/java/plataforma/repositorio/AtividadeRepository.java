package plataforma.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import plataforma.entidades.Atividade;

import java.util.List;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    boolean existsByProblemaId(Long problemaId);

    boolean existsByEstrategiaId(Long estrategiaId);

    boolean existsByLlmPadraoId(Long llmId);

    List<Atividade> findByTurma_IdOrderByIdAsc(Long turmaId);
}
