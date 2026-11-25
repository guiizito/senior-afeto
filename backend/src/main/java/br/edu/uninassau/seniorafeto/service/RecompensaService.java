package br.edu.uninassau.seniorafeto.service;

import br.edu.uninassau.seniorafeto.domain.RecompensaFamiliar;
import br.edu.uninassau.seniorafeto.domain.enums.StatusVinculo;
import br.edu.uninassau.seniorafeto.dto.RecompensaDtos.EnviarRecompensa;
import br.edu.uninassau.seniorafeto.dto.RecompensaDtos.RecompensaResposta;
import br.edu.uninassau.seniorafeto.repository.RecompensaFamiliarRepository;
import br.edu.uninassau.seniorafeto.repository.VinculoCuidadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RecompensaService {

    private final RecompensaFamiliarRepository repository;
    private final VinculoCuidadoRepository vinculoRepository;

    public RecompensaService(RecompensaFamiliarRepository repository,
                             VinculoCuidadoRepository vinculoRepository) {
        this.repository = repository;
        this.vinculoRepository = vinculoRepository;
    }

    @Transactional
    public RecompensaResposta enviar(EnviarRecompensa req) {
        // Controle de acesso LGPD: só cuidador com vínculo ATIVO pode interagir com o idoso.
        boolean autorizado = vinculoRepository.existsByIdosoIdAndCuidadorIdAndStatus(
                req.idosoId(), req.cuidadorId(), StatusVinculo.ATIVO);
        if (!autorizado) {
            throw new IllegalStateException(
                    "Cuidador não autorizado a enviar recompensas a este idoso.");
        }

        RecompensaFamiliar r = new RecompensaFamiliar();
        r.setIdosoId(req.idosoId());
        r.setCuidadorId(req.cuidadorId());
        r.setTipo(req.tipo());
        r.setUrlMidia(req.urlMidia());
        r.setMensagem(req.mensagem());
        return RecompensaResposta.de(repository.save(r));
    }

    @Transactional(readOnly = true)
    public List<RecompensaResposta> listar(UUID idosoId) {
        return repository.findByIdosoIdOrderByEnviadoEmDesc(idosoId)
                .stream().map(RecompensaResposta::de).toList();
    }
}
