package br.edu.uninassau.seniorafeto.controller;

import br.edu.uninassau.seniorafeto.dto.AtividadeDtos.AtividadeResposta;
import br.edu.uninassau.seniorafeto.dto.AtividadeDtos.CriarAtividade;
import br.edu.uninassau.seniorafeto.service.AtividadeService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AtividadeController {

    private final AtividadeService service;

    public AtividadeController(AtividadeService service) {
        this.service = service;
    }

    /** Agenda do idoso. Sem o parâmetro 'data', devolve a de hoje. */
    @GetMapping("/idosos/{idosoId}/atividades")
    public List<AtividadeResposta> listar(
            @PathVariable UUID idosoId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.listar(idosoId, data);
    }

    /** Cadastro de uma nova atividade pelo app do idoso. */
    @PostMapping("/idosos/{idosoId}/atividades")
    @ResponseStatus(HttpStatus.CREATED)
    public AtividadeResposta criar(@PathVariable UUID idosoId,
                                   @Valid @RequestBody CriarAtividade req) {
        return service.criar(idosoId, req);
    }

    /** Conclusão em "1 toque". */
    @PatchMapping("/atividades/{atividadeId}/concluir")
    public AtividadeResposta concluir(@PathVariable UUID atividadeId) {
        return service.concluir(atividadeId);
    }

    /** Desfaz uma conclusão marcada por engano. */
    @PatchMapping("/atividades/{atividadeId}/reabrir")
    public AtividadeResposta reabrir(@PathVariable UUID atividadeId) {
        return service.reabrir(atividadeId);
    }

    /** Remoção da agenda (cancelamento lógico — preserva o histórico). */
    @DeleteMapping("/atividades/{atividadeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable UUID atividadeId) {
        service.cancelar(atividadeId);
    }
}
