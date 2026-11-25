package br.edu.uninassau.seniorafeto.repository;

import br.edu.uninassau.seniorafeto.domain.RegistroAdesao;
import br.edu.uninassau.seniorafeto.repository.projection.AdesaoSemanalView;
import br.edu.uninassau.seniorafeto.repository.projection.HumorSemanalView;
import br.edu.uninassau.seniorafeto.repository.projection.RotinaSemanalView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/**
 * Consultas do painel do cuidador, lendo as views criadas no banco
 * (vw_adesao_semanal, vw_humor_semanal e vw_rotina_semanal). Os aliases entre
 * aspas preservam o
 * camelCase esperado pelas projeções.
 */
public interface DashboardRepository extends JpaRepository<RegistroAdesao, UUID> {

    @Query(value = """
        SELECT idoso_id        AS "idosoId",
               idoso           AS "idoso",
               doses_previstas AS "dosesPrevistas",
               doses_confirmadas AS "dosesConfirmadas",
               percentual_adesao AS "percentualAdesao"
        FROM vw_adesao_semanal
        WHERE idoso_id = :idosoId
    """, nativeQuery = true)
    Optional<AdesaoSemanalView> adesaoSemanal(@Param("idosoId") UUID idosoId);

    @Query(value = """
        SELECT idoso_id      AS "idosoId",
               media_humor   AS "mediaHumor",
               total_checkins AS "totalCheckins",
               ultimo_checkin AS "ultimoCheckin"
        FROM vw_humor_semanal
        WHERE idoso_id = :idosoId
    """, nativeQuery = true)
    Optional<HumorSemanalView> humorSemanal(@Param("idosoId") UUID idosoId);

    @Query(value = """
        SELECT idoso_id              AS "idosoId",
               idoso                 AS "idoso",
               atividades_previstas  AS "atividadesPrevistas",
               atividades_concluidas AS "atividadesConcluidas",
               percentual_rotina     AS "percentualRotina"
        FROM vw_rotina_semanal
        WHERE idoso_id = :idosoId
    """, nativeQuery = true)
    Optional<RotinaSemanalView> rotinaSemanal(@Param("idosoId") UUID idosoId);
}
