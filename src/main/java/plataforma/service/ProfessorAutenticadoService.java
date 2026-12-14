
package plataforma.service;

import plataforma.entidades.Professor;
import plataforma.repositorio.ProfessorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Service
public class ProfessorAutenticadoService {

    private final ProfessorRepository professores;

    public ProfessorAutenticadoService(
            ProfessorRepository professores) {

        this.professores = professores;
    }

    public Long obterId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Autenticação necessária"
            );
        }

        Professor professor = professores
            .findByEmailIgnoreCase(principal.getName())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Professor não identificado"
                )
            );

        return professor.id;
    }
}
