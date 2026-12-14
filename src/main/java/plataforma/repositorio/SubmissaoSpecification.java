
package plataforma.repositorio;

import plataforma.entidades.Submissao;
import plataforma.enums.StatusSubmissao;

import org.springframework.data.jpa.domain.Specification;

public class SubmissaoSpecification {

    public static Specification<Submissao> porAtividade(
            Long atividadeId) {

        return (root, query, cb) ->
            cb.equal(
                root.get("atividade").get("id"),
                atividadeId
            );
    }

    public static Specification<Submissao> porStatus(
            StatusSubmissao status) {

        return (root, query, cb) ->
            cb.equal(
                root.get("status"),
                status
            );
    }
}
