package br.edu.uninassau.seniorafeto.dto;

import br.edu.uninassau.seniorafeto.domain.Atividade;
import br.edu.uninassau.seniorafeto.domain.enums.StatusAtividade;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** DTOs da rotina de atividades. */
public final class AtividadeDtos {

    private AtividadeDtos() {}

    /**
     * Cadastro feito pelo idoso no app (ou pelo cuidador no painel).
     * 'horario' e 'data' são opcionais: sem eles, a atividade é de hoje,
     * em qualquer momento do dia.
     */
    public record CriarAtividade(
            @NotBlank @Size(min = 2, max = 120) String titulo,
            @Size(max = 500) String descricao,
            @JsonFormat(pattern = "HH:mm") LocalTime horario,
            LocalDate dataPrevista
    ) {}

    public record AtividadeResposta(
            UUID id,
            String titulo,
            String descricao,
            @JsonFormat(pattern = "HH:mm") LocalTime horario,
            LocalDate dataPrevista,
            StatusAtividade status
    ) {
        public static AtividadeResposta de(Atividade a) {
            return new AtividadeResposta(a.getId(), a.getTitulo(), a.getDescricao(),
                    a.getHorario(), a.getDataPrevista(), a.getStatus());
        }
    }
}
