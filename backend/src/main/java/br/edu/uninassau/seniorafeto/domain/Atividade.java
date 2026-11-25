package br.edu.uninassau.seniorafeto.domain;

import br.edu.uninassau.seniorafeto.domain.enums.StatusAtividade;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Compromisso da rotina do idoso (caminhada, consulta, ligação para a família).
 * Complementa a medicação: é o que sustenta autonomia e vínculo.
 */
@Entity
@Table(name = "atividade")
@Getter
@Setter
@NoArgsConstructor
public class Atividade {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "idoso_id", nullable = false, columnDefinition = "uuid")
    private UUID idosoId;

    @Column(nullable = false)
    private String titulo;

    private String descricao;

    /** Dia do compromisso. Por padrão, hoje. */
    @Column(name = "data_prevista", nullable = false)
    private LocalDate dataPrevista = LocalDate.now();

    /** Horário previsto; nulo significa "em qualquer momento do dia". */
    private LocalTime horario;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "status_atividade", nullable = false)
    private StatusAtividade status = StatusAtividade.PENDENTE;

    /**
     * Carimbo da conclusão. O banco o mantém coerente com o status
     * (trigger tg_atividade_conclusao), por isso não é escrito pela aplicação.
     */
    @Column(name = "concluida_em", insertable = false, updatable = false)
    private OffsetDateTime concluidaEm;

    /** Quem cadastrou: o próprio idoso ou um cuidador vinculado. */
    @Column(name = "criada_por", columnDefinition = "uuid")
    private UUID criadaPor;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private OffsetDateTime criadoEm;
}
