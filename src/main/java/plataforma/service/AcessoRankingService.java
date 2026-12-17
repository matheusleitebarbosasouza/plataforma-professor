package plataforma.service;

import plataforma.entidades.Estudante;
import plataforma.entidades.Professor;
import plataforma.entidades.Turma;
import plataforma.repositorio.EstudanteRepository;
import plataforma.repositorio.ProfessorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Service
public class AcessoRankingService {

    private final EstudanteRepository estudantes;
    private final ProfessorRepository professores;

    public AcessoRankingService(
            EstudanteRepository estudantes,
            ProfessorRepository professores) {
        this.estudantes = estudantes;
        this.professores = professores;
    }

    /**
     * US17: estudante consulta somente rankings de turmas das quais participa;
     * professor consulta somente rankings das turmas pelas quais responde.
     */
    public void validarAcesso(Turma turma, Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Autenticação necessária"
            );
        }

        String identificador = principal.getName();

        Estudante estudante = estudantes.findByMatricula(identificador)
            .orElse(null);

        if (estudante != null) {
            boolean participaDaTurma = turma.estudantes.stream()
                .anyMatch(e -> e.id.equals(estudante.id));

            if (!participaDaTurma) {
                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Estudante não participa desta turma"
                );
            }
            return;
        }

        Professor professor = professores
            .findByEmailIgnoreCase(identificador)
            .orElse(null);

        if (professor != null) {
            if (turma.professorResponsavel == null
                    || !turma.professorResponsavel.id.equals(professor.id)) {
                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Professor não é responsável por esta turma"
                );
            }
            return;
        }

        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN, "Usuário autenticado não identificado"
        );
    }
}