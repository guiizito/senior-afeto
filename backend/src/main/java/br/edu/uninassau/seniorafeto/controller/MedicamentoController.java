package br.edu.uninassau.seniorafeto.controller;

import br.edu.uninassau.seniorafeto.dto.MedicamentoDtos.CriarMedicamento;
import br.edu.uninassau.seniorafeto.dto.MedicamentoDtos.MedicamentoResposta;
import br.edu.uninassau.seniorafeto.service.MedicamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/idosos/{idosoId}/medicamentos")
public class MedicamentoController {

    private final MedicamentoService service;

    public MedicamentoController(MedicamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<MedicamentoResposta> listar(@PathVariable UUID idosoId) {
        return service.listar(idosoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicamentoResposta criar(@PathVariable UUID idosoId,
                                     @Valid @RequestBody CriarMedicamento req) {
        return service.criar(idosoId, req);
    }
}
