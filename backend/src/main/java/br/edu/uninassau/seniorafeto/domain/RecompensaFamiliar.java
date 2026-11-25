package br.edu.uninassau.seniorafeto.domain;

import br.edu.uninassau.seniorafeto.domain.enums.TipoRecompensa;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

/** "Pílula afetuosa": áudio/foto/mensagem enviada pela família ao idoso. */
@Entity
@Table(name = "recompensa_familiar")
@Getter
@Setter
@NoArgsConstructor
public class RecompensaFamiliar {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "idoso_id", nullable = false, columnDefinition = "uuid")
    private UUID idosoId;

    @Column(name = "cuidador_id", nullable = false, columnDefinition = "uuid")
    private UUID cuidadorId;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "tipo_recompensa", nullable = false)
    private TipoRecompensa tipo;

    @Column(name = "url_midia")
    private String urlMidia;

    private String mensagem;

    @CreationTimestamp
    @Column(name = "enviado_em", updatable = false)
    private OffsetDateTime enviadoEm;

    @Column(name = "visto_em")
    private OffsetDateTime vistoEm;
}
