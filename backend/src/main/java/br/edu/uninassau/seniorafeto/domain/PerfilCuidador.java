package br.edu.uninassau.seniorafeto.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Dados específicos do cuidador/familiar (especialização 1:1 de {@link Usuario}). */
@Entity
@Table(name = "perfil_cuidador")
@Getter
@Setter
@NoArgsConstructor
public class PerfilCuidador {

    @Id
    @Column(name = "usuario_id", columnDefinition = "uuid")
    private UUID usuarioId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private String parentesco;
}
