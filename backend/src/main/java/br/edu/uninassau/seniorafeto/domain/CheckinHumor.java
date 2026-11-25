package br.edu.uninassau.seniorafeto.domain;

import br.edu.uninassau.seniorafeto.domain.enums.OrigemCheckin;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Check-in diário de humor (índice 1..5). A {@code transcricao} (texto do áudio/relato)
 * é sensível e fica cifrada no banco (LGPD) via {@link ColumnTransformer}.
 */
@Entity
@Table(name = "checkin_humor")
@Getter
@Setter
@NoArgsConstructor
public class CheckinHumor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "idoso_id", nullable = false, columnDefinition = "uuid")
    private UUID idosoId;

    @Column(name = "data_referencia", nullable = false)
    private LocalDate dataReferencia = LocalDate.now();

    @Column(name = "indice_humor", nullable = false)
    private Short indiceHumor;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "origem_checkin", nullable = false)
    private OrigemCheckin origem;

    @Column(columnDefinition = "bytea")
    @ColumnTransformer(read = "lgpd_decifrar(transcricao)", write = "lgpd_cifrar(?)")
    private String transcricao;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private OffsetDateTime criadoEm;
}
