package br.edu.uninassau.seniorafeto.service;

import br.edu.uninassau.seniorafeto.domain.Atividade;
import br.edu.uninassau.seniorafeto.domain.enums.StatusAtividade;
import br.edu.uninassau.seniorafeto.dto.AtividadeDtos.AtividadeResposta;
import br.edu.uninassau.seniorafeto.dto.AtividadeDtos.CriarAtividade;
import br.edu.uninassau.seniorafeto.exception.RecursoNaoEncontradoException;
import br.edu.uninassau.seniorafeto.repository.AtividadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class AtividadeService {

    private final AtividadeRepository repository;

    public AtividadeService(AtividadeRepository repository) {
        this.repository = repository;
    }

    /** Agenda do dia (padrão: hoje), já sem as atividades canceladas. */
    @Transactional(readOnly = true)
    public List<AtividadeResposta> listar(UUID idosoId, LocalDate data) {
        LocalDate dia = (data != null) ? data : LocalDate.now();
        return repository.buscarAgendaDoDia(idosoId, dia, StatusAtividade.CANCELADA)
                .stream().map(AtividadeResposta::de).toList();
    }

    @Transactional
    public AtividadeResposta criar(UUID idosoId, CriarAtividade req) {
        Atividade a = new Atividade();
        a.setIdosoId(idosoId);
        a.setTitulo(req.titulo().trim());
        a.setDescricao(req.descricao());
        a.setHorario(req.horario());
        a.setDataPrevista(req.dataPrevista() != null ? req.dataPrevista() : LocalDate.now());
        // No MVP o app do idoso é a própria conta dele; com autenticação, este
        // campo passa a vir do usuário da sessão (que pode ser o cuidador).
        a.setCriadaPor(idosoId);
        return AtividadeResposta.de(repository.save(a));
    }

    /** Conclusão em "1 toque", espelhando a confirmação de dose. */
    @Transactional
    public AtividadeResposta concluir(UUID atividadeId) {
        Atividade a = buscar(atividadeId);
        a.setStatus(StatusAtividade.CONCLUIDA);
        return AtividadeResposta.de(repository.save(a));
    }

    /** Reabre uma atividade marcada por engano — erro de toque é comum no público 60+. */
    @Transactional
    public AtividadeResposta reabrir(UUID atividadeId) {
        Atividade a = buscar(atividadeId);
        a.setStatus(StatusAtividade.PENDENTE);
        return AtividadeResposta.de(repository.save(a));
    }

    /**
     * Exclusão lógica: a atividade vira CANCELADA e some das listas, mas
     * permanece no banco para o histórico e para a trilha de auditoria.
     */
    @Transactional
    public void cancelar(UUID atividadeId) {
        Atividade a = buscar(atividadeId);
        a.setStatus(StatusAtividade.CANCELADA);
        repository.save(a);
    }

    private Atividade buscar(UUID atividadeId) {
        return repository.findById(atividadeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Atividade não encontrada: " + atividadeId));
    }
}
