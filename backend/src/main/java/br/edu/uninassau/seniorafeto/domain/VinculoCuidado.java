package br.edu.uninassau.seniorafeto.domain;

import br.edu.uninassau.seniorafeto.domain.enums.StatusVinculo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Vínculo N:N cuidador↔idoso, com autorização (base do controle de acesso LGPD). */
@Entity
@Table(name = "vinculo_cuidado")
@Getter
@Setter
@NoArgsConstructor
public class VinculoCuidado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "idoso_id", nullable = false, columnDefinition = "uuid")
    private UUID idosoId;

    @Column(name = "cuidador_id", nullable = false, columnDefinition = "uuid")
    private UUID cuidadorId;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "status_vinculo", nullable = false)
    private StatusVinculo status = StatusVinculo.PENDENTE;

    @Column(name = "autorizado_em")
    private OffsetDateTime autorizadoEm;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private OffsetDateTime criadoEm;
}
