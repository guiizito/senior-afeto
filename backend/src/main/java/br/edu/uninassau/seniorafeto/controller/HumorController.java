package br.edu.uninassau.seniorafeto.controller;

import br.edu.uninassau.seniorafeto.dto.HumorDtos.CheckinRequest;
import br.edu.uninassau.seniorafeto.dto.HumorDtos.CheckinResposta;
import br.edu.uninassau.seniorafeto.service.HumorIaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/idosos/{idosoId}/checkins")
public class HumorController {

    private final HumorIaService service;

    public HumorController(HumorIaService service) {
        this.service = service;
    }

    /** Check-in de humor do idoso; retorna a mensagem acolhedora da IA. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CheckinResposta registrar(@PathVariable UUID idosoId,
                                     @Valid @RequestBody CheckinRequest req) {
        return service.registrar(idosoId, req);
    }
}
