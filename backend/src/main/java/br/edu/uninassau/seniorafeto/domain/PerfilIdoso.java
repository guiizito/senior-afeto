package br.edu.uninassau.seniorafeto.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;

import java.util.UUID;

/**
 * Dados específicos do idoso. O {@code usuario_id} é PK e FK (especialização 1:1).
 * A coluna {@code observacoes_saude} é sensível e fica cifrada no banco (LGPD):
 * o {@link ColumnTransformer} aplica lgpd_cifrar/lgpd_decifrar de forma transparente.
 * Requer que a sessão tenha definido {@code app.chave_lgpd}.
 */
@Entity
@Table(name = "perfil_idoso")
@Getter
@Setter
@NoArgsConstructor
public class PerfilIdoso {

    @Id
    @Column(name = "usuario_id", columnDefinition = "uuid")
    private UUID usuarioId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "usa_alto_contraste", nullable = false)
    private boolean usaAltoContraste = true;

    @Column(name = "usa_fonte_ampliada", nullable = false)
    private boolean usaFonteAmpliada = true;

    @Column(name = "usa_comandos_voz", nullable = false)
    private boolean usaComandosVoz = true;

    @Column(name = "observacoes_saude", columnDefinition = "bytea")
    @ColumnTransformer(read = "lgpd_decifrar(observacoes_saude)", write = "lgpd_cifrar(?)")
    private String observacoesSaude;
}
