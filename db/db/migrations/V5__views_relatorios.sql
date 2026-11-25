-- =====================================================================
-- Sénior Afeto | V5 — Views de relatório (dashboard do cuidador)
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Views que alimentam o painel passivo de monitoramento: adesão semanal,
-- humor semanal, doses do dia e vínculos autorizados (controle de acesso).
-- =====================================================================

-- Vínculos efetivamente autorizados (usado pela aplicação para liberar acesso)
CREATE OR REPLACE VIEW vw_vinculo_autorizado AS
SELECT v.idoso_id,
       v.cuidador_id,
       v.autorizado_em
FROM   vinculo_cuidado v
WHERE  v.status = 'ATIVO';

-- % de adesão medicamentosa dos últimos 7 dias, por idoso
CREATE OR REPLACE VIEW vw_adesao_semanal AS
SELECT pi.usuario_id AS idoso_id,
       u.nome_completo AS idoso,
       count(ra.id) FILTER (
           WHERE ra.momento_previsto >= now() - interval '7 days'
       ) AS doses_previstas,
       count(ra.id) FILTER (
           WHERE ra.status = 'CONFIRMADO'
             AND ra.momento_previsto >= now() - interval '7 days'
       ) AS doses_confirmadas,
       round(
           100.0 * count(ra.id) FILTER (
               WHERE ra.status = 'CONFIRMADO'
                 AND ra.momento_previsto >= now() - interval '7 days'
           )
           / NULLIF(count(ra.id) FILTER (
               WHERE ra.momento_previsto >= now() - interval '7 days'
           ), 0),
           1
       ) AS percentual_adesao
FROM   perfil_idoso pi
JOIN   usuario u               ON u.id = pi.usuario_id
LEFT JOIN medicamento m        ON m.idoso_id = pi.usuario_id
LEFT JOIN cronograma_medicacao c ON c.medicamento_id = m.id
LEFT JOIN registro_adesao ra   ON ra.cronograma_id = c.id
GROUP BY pi.usuario_id, u.nome_completo;

-- Média do índice de humor (1..5) dos últimos 7 dias, por idoso
CREATE OR REPLACE VIEW vw_humor_semanal AS
SELECT ch.idoso_id,
       round(avg(ch.indice_humor)::numeric, 2) AS media_humor,
       count(*) AS total_checkins,
       max(ch.data_referencia) AS ultimo_checkin
FROM   checkin_humor ch
WHERE  ch.data_referencia >= current_date - 7
GROUP BY ch.idoso_id;

-- Doses previstas para hoje (lembretes do app do idoso)
CREATE OR REPLACE VIEW vw_doses_do_dia AS
SELECT ra.id AS registro_id,
       m.idoso_id,
       m.nome AS medicamento,
       m.dosagem,
       ra.momento_previsto,
       ra.status
FROM   registro_adesao ra
JOIN   cronograma_medicacao c ON c.id = ra.cronograma_id
JOIN   medicamento m          ON m.id = c.medicamento_id
WHERE  ra.data_prevista = current_date
ORDER BY ra.momento_previsto;
