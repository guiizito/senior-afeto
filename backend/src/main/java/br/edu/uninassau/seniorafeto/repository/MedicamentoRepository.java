package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MedicamentoRepository extends JpaRepository<Medicamento, UUID> {
    List<Medicamento> findByIdosoIdAndAtivoTrueOrderByNome(UUID idosoId);
}
