package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.RecompensaFamiliar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RecompensaFamiliarRepository extends JpaRepository<RecompensaFamiliar, UUID> {
    List<RecompensaFamiliar> findByIdosoIdOrderByEnviadoEmDesc(UUID idosoId);
}
