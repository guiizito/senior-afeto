-- =====================================================================
-- Sénior Afeto | V3 — Índices de desempenho
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Índices sobre chaves estrangeiras e padrões de consulta frequentes
-- (dashboard do cuidador, lembretes do dia, histórico de humor).
-- =====================================================================

-- Busca de login e filtro por papel
CREATE UNIQUE INDEX idx_usuario_email_lower ON usuario (lower(email));
CREATE INDEX idx_usuario_tipo ON usuario (tipo);

-- Vínculos (controle de acesso do cuidador)
CREATE INDEX idx_vinculo_cuidador ON vinculo_cuidado (cuidador_id);
CREATE INDEX idx_vinculo_idoso    ON vinculo_cuidado (idoso_id);
CREATE INDEX idx_vinculo_status   ON vinculo_cuidado (status);

-- Medicação e cronograma
CREATE INDEX idx_medicamento_idoso   ON medicamento (idoso_id) WHERE ativo;
CREATE INDEX idx_cronograma_medicam  ON cronograma_medicacao (medicamento_id) WHERE ativo;

-- Adesão: lembretes do dia e relatórios dos últimos 7 dias
CREATE INDEX idx_adesao_cronograma ON registro_adesao (cronograma_id, data_prevista);
CREATE INDEX idx_adesao_momento    ON registro_adesao (momento_previsto);
CREATE INDEX idx_adesao_pendente   ON registro_adesao (momento_previsto) WHERE status = 'PENDENTE';

-- Humor e IA (histórico por idoso)
CREATE INDEX idx_humor_idoso_data ON checkin_humor (idoso_id, data_referencia DESC);
CREATE INDEX idx_ia_idoso_data    ON interacao_ia (idoso_id, criado_em DESC);

-- Alertas abertos (fila de atenção)
CREATE INDEX idx_alerta_aberto ON alerta_seguranca (idoso_id) WHERE NOT resolvido;

-- Recompensas (caixa de entrada do idoso / enviadas pelo cuidador)
CREATE INDEX idx_recompensa_idoso    ON recompensa_familiar (idoso_id, enviado_em DESC);
CREATE INDEX idx_recompensa_cuidador ON recompensa_familiar (cuidador_id);

-- Assinaturas ativas por cuidador
CREATE INDEX idx_assinatura_cuidador ON assinatura (cuidador_id);

-- Auditoria (consulta por entidade e por período)
CREATE INDEX idx_auditoria_entidade ON log_auditoria (entidade, entidade_id);
CREATE INDEX idx_auditoria_data     ON log_auditoria (criado_em DESC);
