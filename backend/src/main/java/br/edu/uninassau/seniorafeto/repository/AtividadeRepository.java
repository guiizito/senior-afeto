package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.Atividade;
import br.edu.uninassau.seniorafeto.domain.enums.StatusAtividade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AtividadeRepository extends JpaRepository<Atividade, UUID> {

    /**
     * Agenda de um dia. Atividades sem horário vão para o fim da lista
     * ("em qualquer momento do dia"), e o desempate é a ordem de cadastro.
     */
    @Query("""
           SELECT a FROM Atividade a
           WHERE a.idosoId = :idosoId
             AND a.dataPrevista = :data
             AND a.status <> :cancelada
           ORDER BY CASE WHEN a.horario IS NULL THEN 1 ELSE 0 END,
                    a.horario,
                    a.criadoEm
           """)
    List<Atividade> buscarAgendaDoDia(@Param("idosoId") UUID idosoId,
                                      @Param("data") LocalDate data,
                                      @Param("cancelada") StatusAtividade cancelada);
}
