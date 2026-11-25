package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.InteracaoIa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InteracaoIaRepository extends JpaRepository<InteracaoIa, UUID> {
}
