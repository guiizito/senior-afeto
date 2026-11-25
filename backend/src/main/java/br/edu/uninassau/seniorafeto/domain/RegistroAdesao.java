package br.edu.uninassau.seniorafeto.domain;

import br.edu.uninassau.seniorafeto.domain.enums.StatusAdesao;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Log de cada dose prevista e sua confirmação (base das métricas de adesão). */
@Entity
@Table(name = "registro_adesao")
@Getter
@Setter
@NoArgsConstructor
public class RegistroAdesao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "cronograma_id", nullable = false, columnDefinition = "uuid")
    private UUID cronogramaId;

    @Column(name = "data_prevista", nullable = false)
    private LocalDate dataPrevista;

    @Column(name = "momento_previsto", nullable = false)
    private OffsetDateTime momentoPrevisto;

    @Column(name = "confirmado_em")
    private OffsetDateTime confirmadoEm;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "status_adesao", nullable = false)
    private StatusAdesao status = StatusAdesao.PENDENTE;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private OffsetDateTime criadoEm;
}
