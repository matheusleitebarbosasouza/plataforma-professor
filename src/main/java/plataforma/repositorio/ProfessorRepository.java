
package plataforma.repositorio;

import plataforma.entidades.Professor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfessorRepository
        extends JpaRepository<Professor, Long> {

    Optional<Professor> findByEmailIgnoreCase(String email);
}
