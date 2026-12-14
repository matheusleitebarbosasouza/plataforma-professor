package plataforma.repositorio;

import plataforma.entidades.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {
    List<Notificacao> findByEstudanteIdOrderByDataHoraDesc(Long estudanteId);
}