-- =====================================================================
-- Sénior Afeto | V6 — Rotina de atividades do idoso
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Além dos remédios, a rotina do idoso tem compromissos que sustentam o
-- vínculo e a autonomia: caminhada, consulta, ligação para a família.
-- Esta migração cria a entidade 'atividade' com a mesma disciplina das
-- demais: domínio fechado por ENUM, integridade por CHECK, auditoria por
-- trigger e view de leitura para o app e para o painel do cuidador.
-- =====================================================================

-- ------------------------------------------------------------------
-- 1. Domínio
-- ------------------------------------------------------------------

DO $$ BEGIN
    CREATE TYPE status_atividade AS ENUM ('PENDENTE', 'CONCLUIDA', 'CANCELADA');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- ------------------------------------------------------------------
-- 2. Tabela
-- ------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS atividade (
    id            uuid             PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id      uuid             NOT NULL REFERENCES perfil_idoso(usuario_id) ON DELETE CASCADE,
    titulo        text             NOT NULL,
    descricao     text,
    data_prevista date             NOT NULL DEFAULT current_date,
    horario       time,                                   -- opcional: "qualquer hora do dia"
    status        status_atividade NOT NULL DEFAULT 'PENDENTE',
    concluida_em  timestamptz,
    criada_por    uuid             REFERENCES usuario(id) ON DELETE SET NULL,
    criado_em     timestamptz      NOT NULL DEFAULT now(),
    atualizado_em timestamptz      NOT NULL DEFAULT now(),

    -- Título precisa ser legível: nem vazio, nem um texto que não cabe na tela do idoso.
    CONSTRAINT ck_atividade_titulo
        CHECK (length(btrim(titulo)) BETWEEN 2 AND 120),

    -- 'concluida_em' existe se, e somente se, a atividade está concluída.
    CONSTRAINT ck_atividade_conclusao
        CHECK ((status = 'CONCLUIDA') = (concluida_em IS NOT NULL))
);

COMMENT ON TABLE  atividade IS
    'Compromisso da rotina do idoso (caminhada, consulta, ligação). Cadastrado pelo próprio idoso no app ou pelo cuidador no painel.';
COMMENT ON COLUMN atividade.horario IS
    'Horário previsto. NULL significa "em qualquer momento do dia".';
COMMENT ON COLUMN atividade.criada_por IS
    'Quem cadastrou: o próprio idoso ou um cuidador vinculado. NULL quando a conta de origem foi excluída.';

-- ------------------------------------------------------------------
-- 3. Índices (padrões de consulta: agenda do dia e fila de pendências)
-- ------------------------------------------------------------------

CREATE INDEX IF NOT EXISTS idx_atividade_idoso_data
    ON atividade (idoso_id, data_prevista DESC, horario NULLS LAST);

CREATE INDEX IF NOT EXISTS idx_atividade_pendente
    ON atividade (idoso_id, data_prevista)
    WHERE status = 'PENDENTE';

-- ------------------------------------------------------------------
-- 4. Triggers
-- ------------------------------------------------------------------

-- 'atualizado_em' automático (reaproveita a função da V4).
DROP TRIGGER IF EXISTS tg_atividade_timestamp ON atividade;
CREATE TRIGGER tg_atividade_timestamp
    BEFORE UPDATE ON atividade
    FOR EACH ROW EXECUTE FUNCTION fn_atualizar_timestamp();

-- Coerência da conclusão: o banco carimba a hora sozinho, para que a
-- aplicação não consiga violar ck_atividade_conclusao por descuido.
CREATE OR REPLACE FUNCTION fn_atividade_conclusao()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.status = 'CONCLUIDA' AND NEW.concluida_em IS NULL THEN
        NEW.concluida_em := now();
    ELSIF NEW.status <> 'CONCLUIDA' THEN
        NEW.concluida_em := NULL;
    END IF;
    RETURN NEW;
END;
$$;
COMMENT ON FUNCTION fn_atividade_conclusao() IS
    'Mantém atividade.concluida_em coerente com o status (ver ck_atividade_conclusao).';

DROP TRIGGER IF EXISTS tg_atividade_conclusao ON atividade;
CREATE TRIGGER tg_atividade_conclusao
    BEFORE INSERT OR UPDATE ON atividade
    FOR EACH ROW EXECUTE FUNCTION fn_atividade_conclusao();

-- Auditoria (reaproveita a função genérica da V4). A atividade não guarda
-- dado sensível de saúde, então pode ser auditada por inteiro.
DROP TRIGGER IF EXISTS tg_auditoria_atividade ON atividade;
CREATE TRIGGER tg_auditoria_atividade
    AFTER INSERT OR UPDATE OR DELETE ON atividade
    FOR EACH ROW EXECUTE FUNCTION fn_auditar();

-- ------------------------------------------------------------------
-- 5. Views de leitura
-- ------------------------------------------------------------------

-- Agenda de hoje (app do idoso) — espelha vw_doses_do_dia.
CREATE OR REPLACE VIEW vw_atividades_do_dia AS
SELECT a.id,
       a.idoso_id,
       a.titulo,
       a.descricao,
       a.horario,
       a.status,
       a.concluida_em
FROM   atividade a
WHERE  a.data_prevista = current_date
  AND  a.status <> 'CANCELADA'
ORDER BY a.horario NULLS LAST, a.criado_em;

-- Cumprimento da rotina nos últimos 7 dias (painel do cuidador) —
-- mesma métrica da vw_adesao_semanal, aplicada às atividades.
CREATE OR REPLACE VIEW vw_rotina_semanal AS
SELECT pi.usuario_id AS idoso_id,
       u.nome_completo AS idoso,
       count(a.id) FILTER (
           WHERE a.data_prevista >= current_date - 7
             AND a.status <> 'CANCELADA'
       ) AS atividades_previstas,
       count(a.id) FILTER (
           WHERE a.data_prevista >= current_date - 7
             AND a.status = 'CONCLUIDA'
       ) AS atividades_concluidas,
       round(
           100.0 * count(a.id) FILTER (
               WHERE a.data_prevista >= current_date - 7
                 AND a.status = 'CONCLUIDA'
           )
           / NULLIF(count(a.id) FILTER (
               WHERE a.data_prevista >= current_date - 7
                 AND a.status <> 'CANCELADA'
           ), 0),
           1
       ) AS percentual_rotina
FROM   perfil_idoso pi
JOIN   usuario u    ON u.id = pi.usuario_id
LEFT JOIN atividade a ON a.idoso_id = pi.usuario_id
GROUP BY pi.usuario_id, u.nome_completo;
