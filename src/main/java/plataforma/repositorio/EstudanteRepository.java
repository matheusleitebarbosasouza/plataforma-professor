package plataforma.repositorio;

import plataforma.entidades.Estudante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstudanteRepository
        extends JpaRepository<Estudante, Long> {

    boolean existsByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);

    Optional<Estudante> findByMatricula(String matricula);
}
