package br.edu.uninassau.seniorafeto.controller;

import br.edu.uninassau.seniorafeto.dto.DashboardDtos.Painel;
import br.edu.uninassau.seniorafeto.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/idosos/{idosoId}/painel")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    /** Painel passivo do cuidador: adesão e humor da semana. */
    @GetMapping
    public Painel painel(@PathVariable UUID idosoId) {
        return service.painel(idosoId);
    }
}
