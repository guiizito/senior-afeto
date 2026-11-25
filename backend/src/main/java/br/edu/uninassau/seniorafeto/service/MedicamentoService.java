package br.edu.uninassau.seniorafeto.service;

import br.edu.uninassau.seniorafeto.domain.Medicamento;
import br.edu.uninassau.seniorafeto.dto.MedicamentoDtos.CriarMedicamento;
import br.edu.uninassau.seniorafeto.dto.MedicamentoDtos.MedicamentoResposta;
import br.edu.uninassau.seniorafeto.repository.MedicamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MedicamentoService {

    private final MedicamentoRepository repository;

    public MedicamentoService(MedicamentoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MedicamentoResposta> listar(UUID idosoId) {
        return repository.findByIdosoIdAndAtivoTrueOrderByNome(idosoId)
                .stream().map(MedicamentoResposta::de).toList();
    }

    @Transactional
    public MedicamentoResposta criar(UUID idosoId, CriarMedicamento req) {
        Medicamento m = new Medicamento();
        m.setIdosoId(idosoId);
        m.setNome(req.nome());
        m.setDosagem(req.dosagem());
        m.setForma(req.forma());
        m.setInstrucoes(req.instrucoes());
        return MedicamentoResposta.de(repository.save(m));
    }
}
