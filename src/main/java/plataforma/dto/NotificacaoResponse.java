package plataforma.dto;

import plataforma.entidades.Notificacao;
import plataforma.enums.StatusSubmissao;
import java.time.LocalDateTime;

public record NotificacaoResponse(
    Long id, Long submissaoId, StatusSubmissao status, String mensagem,
    LocalDateTime dataHora, boolean lida
) {
    public static NotificacaoResponse from(Notificacao n) {
        return new NotificacaoResponse(n.id, n.submissao.id, n.status, n.mensagem, n.dataHora, n.lida);
    }
}
