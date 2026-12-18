package plataforma.repositorio;

import plataforma.entidades.LLM;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LLMRepository
        extends JpaRepository<LLM, Long> {
}
