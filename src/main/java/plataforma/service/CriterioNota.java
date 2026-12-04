
package plataforma.service;

import plataforma.entidades.Avaliacao;

import java.util.List;
import java.util.Optional;

public interface CriterioNota {

    Optional<Avaliacao> selecionar(
        List<Avaliacao> avaliacoes
    );
}
