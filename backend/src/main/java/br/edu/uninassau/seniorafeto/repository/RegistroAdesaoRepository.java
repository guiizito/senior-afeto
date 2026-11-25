package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.RegistroAdesao;
import br.edu.uninassau.seniorafeto.repository.projection.DoseDoDiaView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroAdesaoRepository extends JpaRepository<RegistroAdesao, UUID> {

    /**
     * Doses previstas de um idoso em uma data (lembretes do dia). Traz o nome e
     * a dosagem do medicamento e o horário do cronograma, porque o cartão do
     * app mostra "Losartana · 50 mg", não um identificador de registro.
     * Os aliases entre aspas preservam o camelCase esperado pela projeção.
     */
    @Query(value = """
        SELECT ra.id              AS "registroId",
               m.nome             AS "medicamento",
               m.dosagem          AS "dosagem",
               c.horario          AS "horario",
               ra.momento_previsto AS "momentoPrevisto",
               ra.confirmado_em   AS "confirmadoEm",
               ra.status::text    AS "status"
        FROM registro_adesao ra
        JOIN cronograma_medicacao c ON c.id = ra.cronograma_id
        JOIN medicamento m          ON m.id = c.medicamento_id
        WHERE m.idoso_id = :idosoId AND ra.data_prevista = :data
        ORDER BY ra.momento_previsto
    """, nativeQuery = true)
    List<DoseDoDiaView> buscarDosesDoDia(@Param("idosoId") UUID idosoId,
                                         @Param("data") LocalDate data);

    /** Uma dose específica, no mesmo formato — usada após a confirmação. */
    @Query(value = """
        SELECT ra.id              AS "registroId",
               m.nome             AS "medicamento",
               m.dosagem          AS "dosagem",
               c.horario          AS "horario",
               ra.momento_previsto AS "momentoPrevisto",
               ra.confirmado_em   AS "confirmadoEm",
               ra.status::text    AS "status"
        FROM registro_adesao ra
        JOIN cronograma_medicacao c ON c.id = ra.cronograma_id
        JOIN medicamento m          ON m.id = c.medicamento_id
        WHERE ra.id = :registroId
    """, nativeQuery = true)
    Optional<DoseDoDiaView> buscarDose(@Param("registroId") UUID registroId);
}
