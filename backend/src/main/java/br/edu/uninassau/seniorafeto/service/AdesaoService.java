package br.edu.uninassau.seniorafeto.service;

import br.edu.uninassau.seniorafeto.domain.RegistroAdesao;
import br.edu.uninassau.seniorafeto.domain.enums.StatusAdesao;
import br.edu.uninassau.seniorafeto.dto.AdesaoDtos.DoseResposta;
import br.edu.uninassau.seniorafeto.exception.RecursoNaoEncontradoException;
import br.edu.uninassau.seniorafeto.repository.RegistroAdesaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AdesaoService {

    private final RegistroAdesaoRepository repository;

    public AdesaoService(RegistroAdesaoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<DoseResposta> dosesDeHoje(UUID idosoId) {
        return repository.buscarDosesDoDia(idosoId, LocalDate.now())
                .stream().map(DoseResposta::de).toList();
    }

    /** Confirmação em "1 toque" da dose pelo idoso. */
    @Transactional
    public DoseResposta confirmar(UUID registroId) {
        RegistroAdesao r = repository.findById(registroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Registro de adesão não encontrado: " + registroId));
        r.setStatus(StatusAdesao.CONFIRMADO);
        r.setConfirmadoEm(OffsetDateTime.now());
        repository.saveAndFlush(r);

        // Relê a dose já com nome e dosagem do medicamento, no mesmo formato
        // da listagem — o app reaproveita a resposta sem um segundo formato.
        return repository.buscarDose(registroId)
                .map(DoseResposta::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Registro de adesão não encontrado: " + registroId));
    }
}
