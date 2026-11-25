package br.edu.uninassau.seniorafeto.dto;

import br.edu.uninassau.seniorafeto.domain.RecompensaFamiliar;
import br.edu.uninassau.seniorafeto.domain.enums.TipoRecompensa;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

/** DTOs das "pílulas afetuosas". */
public final class RecompensaDtos {

    private RecompensaDtos() {}

    public record EnviarRecompensa(
            @NotNull UUID idosoId,
            @NotNull UUID cuidadorId,
            @NotNull TipoRecompensa tipo,
            String urlMidia,
            String mensagem
    ) {}

    public record RecompensaResposta(
            UUID id,
            TipoRecompensa tipo,
            String urlMidia,
            String mensagem,
            OffsetDateTime enviadoEm,
            OffsetDateTime vistoEm
    ) {
        public static RecompensaResposta de(RecompensaFamiliar r) {
            return new RecompensaResposta(r.getId(), r.getTipo(), r.getUrlMidia(),
                    r.getMensagem(), r.getEnviadoEm(), r.getVistoEm());
        }
    }
}
