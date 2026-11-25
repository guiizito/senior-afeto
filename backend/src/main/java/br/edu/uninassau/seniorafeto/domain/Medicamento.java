package br.edu.uninassau.seniorafeto.domain;

import br.edu.uninassau.seniorafeto.domain.enums.FormaMedicamento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Medicamento de um idoso. */
@Entity
@Table(name = "medicamento")
@Getter
@Setter
@NoArgsConstructor
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "idoso_id", nullable = false, columnDefinition = "uuid")
    private UUID idosoId;

    @Column(nullable = false)
    private String nome;

    private String dosagem;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "forma_medicamento", nullable = false)
    private FormaMedicamento forma = FormaMedicamento.COMPRIMIDO;

    private String instrucoes;

    @Column(nullable = false)
    private boolean ativo = true;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private OffsetDateTime criadoEm;
}
