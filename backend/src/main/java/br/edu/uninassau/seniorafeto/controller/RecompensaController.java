package br.edu.uninassau.seniorafeto.controller;

import br.edu.uninassau.seniorafeto.dto.RecompensaDtos.EnviarRecompensa;
import br.edu.uninassau.seniorafeto.dto.RecompensaDtos.RecompensaResposta;
import br.edu.uninassau.seniorafeto.service.RecompensaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class RecompensaController {

    private final RecompensaService service;

    public RecompensaController(RecompensaService service) {
        this.service = service;
    }

    /** Cuidador envia uma "pílula afetuosa" (áudio/foto/mensagem). */
    @PostMapping("/recompensas")
    @ResponseStatus(HttpStatus.CREATED)
    public RecompensaResposta enviar(@Valid @RequestBody EnviarRecompensa req) {
        return service.enviar(req);
    }

    /** Caixa de recompensas recebidas pelo idoso. */
    @GetMapping("/idosos/{idosoId}/recompensas")
    public List<RecompensaResposta> listar(@PathVariable UUID idosoId) {
        return service.listar(idosoId);
    }
}
