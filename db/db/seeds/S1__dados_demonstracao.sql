-- =====================================================================
-- Sénior Afeto | S1 — Dados de demonstração
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Popula um cenário realista (personas do documento: Dona Neide e Roberto)
-- para validar o schema e demonstrar as views do dashboard.
--
-- ATENÇÃO: a chave abaixo é apenas DEMONSTRATIVA. Em produção, a aplicação
-- define app.chave_lgpd a partir de um cofre de segredos.
-- =====================================================================

-- Planos (Freemium / Premium)
INSERT INTO plano (codigo, nome, preco_mensal, descricao) VALUES
    ('FREE',    'Gratuito', 0.00,  'Uso essencial do idoso: lembretes, check-in e IA empática.'),
    ('PREMIUM', 'Premium',  19.90, 'Cuidador: relatórios avançados, tendências de humor e exportação PDF.');

DO $$
DECLARE
    v_idoso_user    uuid;
    v_cuidador_user uuid;
    v_med_losartana uuid;
    v_med_metformina uuid;
    v_cron_los_manha uuid;
    v_cron_met_noite uuid;
    v_checkin        uuid;
    v_plano_premium  uuid;
    d int;
BEGIN
    -- Chave de criptografia LGPD (somente para o seed de demonstração)
    PERFORM set_config('app.chave_lgpd', 'chave-demo-NAO-usar-em-producao', false);

    -- ---------- Usuários e perfis ----------
    -- UUIDs fixos de demonstração: o app mobile e os exemplos de curl da
    -- documentação apontam para eles, então o cenário precisa ser reprodutível.
    INSERT INTO usuario (id, tipo, nome_completo, email, senha_hash, telefone, data_nascimento)
    VALUES ('00000000-0000-0000-0000-000000000001',
            'IDOSO', 'Neide Santos Oliveira', 'neide@exemplo.com',
            '$2a$10$DEMOhashDemoDemoDemoDemoDemoDemoDemoDemoDemoDe', '79999990001', '1958-04-12')
    RETURNING id INTO v_idoso_user;

    INSERT INTO perfil_idoso (usuario_id, usa_alto_contraste, usa_fonte_ampliada, usa_comandos_voz, observacoes_saude)
    VALUES (v_idoso_user, true, true, true, lgpd_cifrar('Pós-AVC leve (2024); diabetes tipo 2 controlada.'));

    INSERT INTO condicao_saude (idoso_id, descricao) VALUES
        (v_idoso_user, 'Hipertensão arterial'),
        (v_idoso_user, 'Diabetes tipo 2');

    INSERT INTO usuario (id, tipo, nome_completo, email, senha_hash, telefone, data_nascimento)
    VALUES ('00000000-0000-0000-0000-000000000002',
            'CUIDADOR', 'Roberto Santos Oliveira', 'roberto@exemplo.com',
            '$2a$10$DEMOhashDemoDemoDemoDemoDemoDemoDemoDemoDemoDe', '79999990002', '1983-09-20')
    RETURNING id INTO v_cuidador_user;

    INSERT INTO perfil_cuidador (usuario_id, parentesco)
    VALUES (v_cuidador_user, 'Filho');

    -- ---------- Vínculo autorizado ----------
    INSERT INTO vinculo_cuidado (idoso_id, cuidador_id, status, autorizado_em)
    VALUES (v_idoso_user, v_cuidador_user, 'ATIVO', now());

    -- ---------- Contatos de emergência ----------
    INSERT INTO contato_emergencia (idoso_id, nome, telefone, parentesco, prioridade) VALUES
        (v_idoso_user, 'Roberto Santos (filho)', '79999990002', 'Filho', 1),
        (v_idoso_user, 'SAMU', '192', 'Emergência', 2);

    -- ---------- Medicamentos e cronograma ----------
    INSERT INTO medicamento (idoso_id, nome, dosagem, forma, instrucoes)
    VALUES (v_idoso_user, 'Losartana', '50 mg', 'COMPRIMIDO', 'Tomar em jejum.')
    RETURNING id INTO v_med_losartana;

    INSERT INTO medicamento (idoso_id, nome, dosagem, forma, instrucoes)
    VALUES (v_idoso_user, 'Metformina', '850 mg', 'COMPRIMIDO', 'Tomar após o jantar.')
    RETURNING id INTO v_med_metformina;

    INSERT INTO cronograma_medicacao (medicamento_id, horario, quantidade)
    VALUES (v_med_losartana, '09:00', 1) RETURNING id INTO v_cron_los_manha;

    INSERT INTO cronograma_medicacao (medicamento_id, horario, quantidade)
    VALUES (v_med_metformina, '20:00', 1) RETURNING id INTO v_cron_met_noite;

    -- Todos os dias da semana (0..6) para os dois horários
    FOR d IN 0..6 LOOP
        INSERT INTO cronograma_dia (cronograma_id, dia_semana) VALUES (v_cron_los_manha, d);
        INSERT INTO cronograma_dia (cronograma_id, dia_semana) VALUES (v_cron_met_noite, d);
    END LOOP;

    -- ---------- Registros de adesão (últimos 7 dias) ----------
    -- Manhã (losartana): tomada corretamente em 6 dos 7 dias
    FOR d IN 0..6 LOOP
        INSERT INTO registro_adesao (cronograma_id, data_prevista, momento_previsto, confirmado_em, status)
        VALUES (
            v_cron_los_manha,
            (current_date - d),
            (current_date - d) + time '09:00',
            CASE WHEN d = 3 THEN NULL ELSE (current_date - d) + time '09:05' END,
            (CASE WHEN d = 3 THEN 'PERDIDO' ELSE 'CONFIRMADO' END)::status_adesao
        );
    END LOOP;

    -- Noite (metformina): tomada em todos os 7 dias
    FOR d IN 0..6 LOOP
        INSERT INTO registro_adesao (cronograma_id, data_prevista, momento_previsto, confirmado_em, status)
        VALUES (
            v_cron_met_noite,
            (current_date - d),
            (current_date - d) + time '20:00',
            (current_date - d) + time '20:10',
            'CONFIRMADO'
        );
    END LOOP;

    -- ---------- Check-ins de humor (últimos 5 dias) ----------
    INSERT INTO checkin_humor (idoso_id, data_referencia, indice_humor, origem, transcricao) VALUES
        (v_idoso_user, current_date,     4, 'ICONE', NULL),
        (v_idoso_user, current_date - 1, 5, 'AUDIO', lgpd_cifrar('Hoje acordei bem, dormi tranquila.')),
        (v_idoso_user, current_date - 2, 3, 'AUDIO', lgpd_cifrar('Senti um pouco de saudade de caminhar na praça.')),
        (v_idoso_user, current_date - 3, 4, 'TEXTO', lgpd_cifrar('Dia calmo, vi as fotos do meu neto.')),
        (v_idoso_user, current_date - 4, 2, 'AUDIO', lgpd_cifrar('Dia mais cansativo, dores no corpo.'));

    SELECT id INTO v_checkin FROM checkin_humor
    WHERE idoso_id = v_idoso_user AND data_referencia = current_date - 2 LIMIT 1;

    -- ---------- Interação com a IA (Gemini) ----------
    INSERT INTO interacao_ia (idoso_id, checkin_id, entrada, resposta, modelo, tokens_entrada, tokens_saida)
    VALUES (
        v_idoso_user, v_checkin,
        lgpd_cifrar('Hoje acordei com um pouco de saudade de caminhar na praça, meio tristonho...'),
        'Compreendo perfeitamente, Dona Neide. Dias assim pedem mais carinho. Lembre-se de tomar seu remedinho das 09h e, se puder, tome um pouco de sol na janela hoje!',
        'gemini-1.5-flash', 38, 51
    );

    -- ---------- Recompensa familiar ----------
    INSERT INTO recompensa_familiar (idoso_id, cuidador_id, tipo, url_midia, mensagem)
    VALUES (v_idoso_user, v_cuidador_user, 'FOTO',
            's3://senior-afeto/recompensas/neto_praca.jpg',
            'Foto do seu neto na praça pra alegrar o dia, mãe!');

    -- ---------- Assinatura Premium do cuidador ----------
    SELECT id INTO v_plano_premium FROM plano WHERE codigo = 'PREMIUM';
    INSERT INTO assinatura (cuidador_id, plano_id, status, iniciada_em, expira_em)
    VALUES (v_cuidador_user, v_plano_premium, 'ATIVA', current_date, current_date + 30);

    -- ---------- Consentimentos LGPD ----------
    INSERT INTO consentimento_lgpd (usuario_id, finalidade, versao_termo) VALUES
        (v_idoso_user,    'tratamento_dados_saude', 'v1.0'),
        (v_idoso_user,    'uso_ia_acolhimento',     'v1.0'),
        (v_cuidador_user, 'acesso_dados_vinculado', 'v1.0');

    RAISE NOTICE 'Seed concluído. Idoso: %, Cuidador: %', v_idoso_user, v_cuidador_user;
END $$;

-- Conferência rápida das views (opcional)
-- SELECT * FROM vw_adesao_semanal;
-- SELECT * FROM vw_humor_semanal;
-- SELECT * FROM vw_doses_do_dia;
