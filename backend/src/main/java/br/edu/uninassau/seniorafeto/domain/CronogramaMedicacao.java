package br.edu.uninassau.seniorafeto.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Horário de tomada de um medicamento. */
@Entity
@Table(name = "cronograma_medicacao")
@Getter
@Setter
@NoArgsConstructor
public class CronogramaMedicacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "medicamento_id", nullable = false, columnDefinition = "uuid")
    private UUID medicamentoId;

    @Column(nullable = false)
    private LocalTime horario;

    @Column(nullable = false)
    private BigDecimal quantidade = BigDecimal.ONE;

    @Column(nullable = false)
    private boolean ativo = true;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private OffsetDateTime criadoEm;
}
