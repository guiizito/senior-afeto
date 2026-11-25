package br.edu.uninassau.seniorafeto.controller;

import br.edu.uninassau.seniorafeto.dto.AdesaoDtos.DoseResposta;
import br.edu.uninassau.seniorafeto.service.AdesaoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AdesaoController {

    private final AdesaoService service;

    public AdesaoController(AdesaoService service) {
        this.service = service;
    }

    /** Lembretes: doses previstas para hoje. */
    @GetMapping("/idosos/{idosoId}/doses-hoje")
    public List<DoseResposta> dosesDeHoje(@PathVariable UUID idosoId) {
        return service.dosesDeHoje(idosoId);
    }

    /** Confirmação em "1 toque" de uma dose. */
    @PatchMapping("/adesoes/{registroId}/confirmar")
    public DoseResposta confirmar(@PathVariable UUID registroId) {
        return service.confirmar(registroId);
    }
}
