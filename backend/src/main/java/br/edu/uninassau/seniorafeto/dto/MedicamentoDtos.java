package br.edu.uninassau.seniorafeto.dto;

import br.edu.uninassau.seniorafeto.domain.Medicamento;
import br.edu.uninassau.seniorafeto.domain.enums.FormaMedicamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** DTOs de medicamento. */
public final class MedicamentoDtos {

    private MedicamentoDtos() {}

    public record CriarMedicamento(
            @NotBlank String nome,
            String dosagem,
            @NotNull FormaMedicamento forma,
            String instrucoes
    ) {}

    public record MedicamentoResposta(
            UUID id,
            String nome,
            String dosagem,
            FormaMedicamento forma,
            String instrucoes,
            boolean ativo
    ) {
        public static MedicamentoResposta de(Medicamento m) {
            return new MedicamentoResposta(m.getId(), m.getNome(), m.getDosagem(),
                    m.getForma(), m.getInstrucoes(), m.isAtivo());
        }
    }
}
