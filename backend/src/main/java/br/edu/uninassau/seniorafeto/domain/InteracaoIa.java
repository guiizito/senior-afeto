package br.edu.uninassau.seniorafeto.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Interação com a IA generativa (Google Gemini). A {@code entrada} do idoso é
 * sensível e fica cifrada no banco (LGPD). A {@code resposta} do assistente, por já
 * ser acolhedora e sem dados pessoais, é armazenada em texto puro.
 */
@Entity
@Table(name = "interacao_ia")
@Getter
@Setter
@NoArgsConstructor
public class InteracaoIa {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "idoso_id", nullable = false, columnDefinition = "uuid")
    private UUID idosoId;

    @Column(name = "checkin_id", columnDefinition = "uuid")
    private UUID checkinId;

    @Column(columnDefinition = "bytea")
    @ColumnTransformer(read = "lgpd_decifrar(entrada)", write = "lgpd_cifrar(?)")
    private String entrada;

    @Column(columnDefinition = "text")
    private String resposta;

    @Column(nullable = false)
    private String modelo = "gemini-3.5-flash-lite";

    @Column(name = "tokens_entrada")
    private Integer tokensEntrada;

    @Column(name = "tokens_saida")
    private Integer tokensSaida;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private OffsetDateTime criadoEm;
}
