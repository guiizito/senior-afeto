package br.edu.uninassau.seniorafeto.dto;

import br.edu.uninassau.seniorafeto.domain.enums.StatusAdesao;
import br.edu.uninassau.seniorafeto.repository.projection.DoseDoDiaView;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

/** DTOs de adesão (doses). */
public final class AdesaoDtos {

    private AdesaoDtos() {}

    /**
     * Lembrete como o app do idoso o exibe: horário em destaque, nome e
     * dosagem do medicamento, e o estado da confirmação.
     */
    public record DoseResposta(
            UUID registroId,
            String medicamento,
            String dosagem,
            @JsonFormat(pattern = "HH:mm") LocalTime horario,
            OffsetDateTime momentoPrevisto,
            OffsetDateTime confirmadoEm,
            StatusAdesao status
    ) {
        public static DoseResposta de(DoseDoDiaView v) {
            return new DoseResposta(v.getRegistroId(), v.getMedicamento(), v.getDosagem(),
                    v.getHorario(), local(v.getMomentoPrevisto()), local(v.getConfirmadoEm()),
                    StatusAdesao.valueOf(v.getStatus()));
        }

        private static OffsetDateTime local(Instant i) {
            return i == null ? null : i.atZone(ZoneId.systemDefault()).toOffsetDateTime();
        }
    }
}
