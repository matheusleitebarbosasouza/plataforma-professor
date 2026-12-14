package plataforma.entidades;

import plataforma.enums.StatusSubmissao;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificacoes")
public class Notificacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "estudante_id", nullable = false)
    public Estudante estudante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "submissao_id", nullable = false)
    public Submissao submissao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public StatusSubmissao status;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String mensagem;

    @Column(nullable = false)
    public LocalDateTime dataHora;

    @Column(nullable = false)
    public boolean lida = false;
}
