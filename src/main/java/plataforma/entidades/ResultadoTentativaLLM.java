
package plataforma.entidades;

import plataforma.enums.StatusResultadoLLM;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "resultados_tentativa_llm",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {
            "submissao_id",
            "numero_tentativa",
            "llm_id"
        }
    )
)
public class ResultadoTentativaLLM {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "submissao_id")
    public Submissao submissao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "llm_id")
    public LLM llm;

    @Column(name = "numero_tentativa", nullable = false)
    public Integer numeroTentativa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public StatusResultadoLLM status;

    public Double nota;

    @Column(columnDefinition = "TEXT")
    public String evidencias;

    @Column(columnDefinition = "TEXT")
    public String justificativa;

    @Column(columnDefinition = "TEXT")
    public String mensagemErro;

    @Column(nullable = false)
    public LocalDateTime dataHora;
}

