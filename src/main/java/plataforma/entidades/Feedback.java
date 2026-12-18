
package plataforma.entidades;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avaliacao_id", nullable = false)
    public Avaliacao avaliacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudante_id", nullable = false)
    public Estudante estudante;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String comentario;

    @Column(nullable = false)
    public Boolean concorda;

    @Column(nullable = false, updatable = false)
    public LocalDateTime dataHora;

    @PrePersist
    public void antesDeSalvar() {
        if (dataHora == null) {
            dataHora = LocalDateTime.now();
        }
    }
}
