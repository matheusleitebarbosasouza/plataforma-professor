
package plataforma.service;

import plataforma.entidades.Estudante;
import plataforma.repositorio.EstudanteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Service
public class EstudanteAutenticadoService {

    private final EstudanteRepository estudantes;

    public EstudanteAutenticadoService(
            EstudanteRepository estudantes) {

        this.estudantes = estudantes;
    }

    public Long obterId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Autenticação necessária"
            );
        }

        Estudante estudante = estudantes
            .findByMatricula(principal.getName())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Estudante não identificado"
                )
            );

        return estudante.id;
    }
}
