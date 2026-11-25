package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.CheckinHumor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CheckinHumorRepository extends JpaRepository<CheckinHumor, UUID> {
    List<CheckinHumor> findByIdosoIdOrderByDataReferenciaDesc(UUID idosoId);
}
