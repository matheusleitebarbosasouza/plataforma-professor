
package plataforma.service;

import plataforma.entidades.Avaliacao;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component("ultimaVersaoStrategy")
public class UltimaVersaoStrategy implements CriterioNota {

    @Override
    public Optional<Avaliacao> selecionar(
            List<Avaliacao> avaliacoes) {

        return avaliacoes.stream()
            .max(Comparator.comparingInt(
                a -> a.submissao.versao
            ));
    }
}
