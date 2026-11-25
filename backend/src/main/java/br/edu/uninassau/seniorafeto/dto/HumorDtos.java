package br.edu.uninassau.seniorafeto.dto;

import br.edu.uninassau.seniorafeto.domain.enums.OrigemCheckin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** DTOs do check-in de humor + resposta da IA. */
public final class HumorDtos {

    private HumorDtos() {}

    public record CheckinRequest(
            @NotNull @Min(1) @Max(5) Short indiceHumor,
            @NotNull OrigemCheckin origem,
            /** Texto do desabafo/transcrição do áudio (será cifrado no banco). */
            String relato
    ) {}

    public record CheckinResposta(
            UUID checkinId,
            UUID interacaoId,
            Short indiceHumor,
            /** Mensagem acolhedora gerada pela IA (Gemini). */
            String respostaAssistente
    ) {}
}
