package br.edu.uninassau.seniorafeto.service;

import br.edu.uninassau.seniorafeto.dto.DashboardDtos.Adesao;
import br.edu.uninassau.seniorafeto.dto.DashboardDtos.Humor;
import br.edu.uninassau.seniorafeto.dto.DashboardDtos.Painel;
import br.edu.uninassau.seniorafeto.dto.DashboardDtos.Rotina;
import br.edu.uninassau.seniorafeto.exception.RecursoNaoEncontradoException;
import br.edu.uninassau.seniorafeto.repository.DashboardRepository;
import br.edu.uninassau.seniorafeto.repository.projection.AdesaoSemanalView;
import br.edu.uninassau.seniorafeto.repository.projection.HumorSemanalView;
import br.edu.uninassau.seniorafeto.repository.projection.RotinaSemanalView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Monta o painel passivo de monitoramento do cuidador a partir das views do banco. */
@Service
public class DashboardService {

    private final DashboardRepository repository;

    public DashboardService(DashboardRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Painel painel(UUID idosoId) {
        Optional<AdesaoSemanalView> a = repository.adesaoSemanal(idosoId);
        Optional<HumorSemanalView> h = repository.humorSemanal(idosoId);
        Optional<RotinaSemanalView> r = repository.rotinaSemanal(idosoId);

        if (a.isEmpty() && h.isEmpty()) {
            throw new RecursoNaoEncontradoException(
                    "Sem dados de monitoramento para o idoso: " + idosoId);
        }

        Adesao adesao = a.map(v -> new Adesao(
                nz(v.getDosesPrevistas()),
                nz(v.getDosesConfirmadas()),
                v.getPercentualAdesao() == null ? 0.0 : v.getPercentualAdesao()
        )).orElse(new Adesao(0, 0, 0.0));

        Humor humor = h.map(v -> new Humor(
                v.getMediaHumor() == null ? 0.0 : v.getMediaHumor(),
                nz(v.getTotalCheckins()),
                v.getUltimoCheckin()
        )).orElse(new Humor(0.0, 0, null));

        Rotina rotina = r.map(v -> new Rotina(
                nz(v.getAtividadesPrevistas()),
                nz(v.getAtividadesConcluidas()),
                v.getPercentualRotina() == null ? 0.0 : v.getPercentualRotina()
        )).orElse(new Rotina(0, 0, 0.0));

        String nome = a.map(AdesaoSemanalView::getIdoso)
                .or(() -> r.map(RotinaSemanalView::getIdoso))
                .orElse(null);
        return new Painel(idosoId, nome, adesao, humor, rotina);
    }

    private static long nz(Long v) {
        return v == null ? 0L : v;
    }
}
