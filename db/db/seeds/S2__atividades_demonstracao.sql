-- =====================================================================
-- Sénior Afeto | S2 — Atividades de demonstração
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Popula a rotina de Dona Neide com atividades de hoje e dos últimos dias,
-- para que a vw_atividades_do_dia (app) e a vw_rotina_semanal (painel do
-- cuidador) tenham o que mostrar na apresentação.
-- =====================================================================

DO $$
DECLARE
    v_idoso    uuid;
    v_cuidador uuid;
    d int;
BEGIN
    SELECT id INTO v_idoso    FROM usuario WHERE email = 'neide@exemplo.com';
    SELECT id INTO v_cuidador FROM usuario WHERE email = 'roberto@exemplo.com';

    IF v_idoso IS NULL THEN
        RAISE EXCEPTION 'Execute antes o seed S1 (usuário neide@exemplo.com não encontrado).';
    END IF;

    -- ---------- Rotina de hoje (aparece no app do idoso) ----------
    INSERT INTO atividade (idoso_id, titulo, descricao, data_prevista, horario, status, criada_por) VALUES
        (v_idoso, 'Caminhada na praça', 'Trinta minutos, no fim da tarde.',
         current_date, '07:30', 'PENDENTE', v_idoso),
        (v_idoso, 'Ligar para o Roberto', 'Combinado da semana: uma ligação por dia.',
         current_date, '18:00', 'PENDENTE', v_cuidador),
        (v_idoso, 'Beber água ao acordar', NULL,
         current_date, NULL, 'CONCLUIDA', v_idoso);

    -- ---------- Histórico dos 6 dias anteriores ----------
    -- Padrão realista: a caminhada falha de vez em quando; a ligação quase nunca.
    FOR d IN 1..6 LOOP
        INSERT INTO atividade (idoso_id, titulo, data_prevista, horario, status, criada_por)
        VALUES (v_idoso, 'Caminhada na praça', current_date - d, '07:30',
                (CASE WHEN d % 3 = 0 THEN 'PENDENTE' ELSE 'CONCLUIDA' END)::status_atividade,
                v_idoso);

        INSERT INTO atividade (idoso_id, titulo, data_prevista, horario, status, criada_por)
        VALUES (v_idoso, 'Ligar para o Roberto', current_date - d, '18:00',
                'CONCLUIDA'::status_atividade, v_cuidador);
    END LOOP;
END $$;
