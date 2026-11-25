package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.CronogramaMedicacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CronogramaMedicacaoRepository extends JpaRepository<CronogramaMedicacao, UUID> {
    List<CronogramaMedicacao> findByMedicamentoIdAndAtivoTrue(UUID medicamentoId);
}
