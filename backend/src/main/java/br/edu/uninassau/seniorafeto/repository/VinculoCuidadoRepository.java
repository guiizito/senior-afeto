package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.VinculoCuidado;
import br.edu.uninassau.seniorafeto.domain.enums.StatusVinculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VinculoCuidadoRepository extends JpaRepository<VinculoCuidado, UUID> {
    /** Controle de acesso LGPD: o cuidador só vê o idoso se houver vínculo ATIVO. */
    boolean existsByIdosoIdAndCuidadorIdAndStatus(UUID idosoId, UUID cuidadorId, StatusVinculo status);
}
