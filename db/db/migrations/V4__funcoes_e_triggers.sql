-- =====================================================================
-- Sénior Afeto | V4 — Funções e Triggers
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Inclui: criptografia LGPD (colunas sensíveis), manutenção automática de
-- 'atualizado_em', validação de integridade de perfis e auditoria.
-- =====================================================================

-- ------------------------------------------------------------------
-- 1. Criptografia LGPD (pgcrypto, simétrica)
--    A chave NÃO fica no banco: a aplicação faz "SET app.chave_lgpd = ..."
--    por sessão, lendo o segredo de um cofre/variável de ambiente na nuvem.
-- ------------------------------------------------------------------

CREATE OR REPLACE FUNCTION lgpd_cifrar(p_texto text)
RETURNS bytea
LANGUAGE sql
AS $$
    SELECT CASE
        WHEN p_texto IS NULL THEN NULL
        ELSE pgp_sym_encrypt(p_texto, current_setting('app.chave_lgpd'))
    END;
$$;
COMMENT ON FUNCTION lgpd_cifrar(text) IS 'Cifra texto sensível (LGPD). Requer SET app.chave_lgpd.';

CREATE OR REPLACE FUNCTION lgpd_decifrar(p_dado bytea)
RETURNS text
LANGUAGE sql
AS $$
    SELECT CASE
        WHEN p_dado IS NULL THEN NULL
        ELSE pgp_sym_decrypt(p_dado, current_setting('app.chave_lgpd'))
    END;
$$;
COMMENT ON FUNCTION lgpd_decifrar(bytea) IS 'Decifra texto sensível (LGPD). Requer SET app.chave_lgpd.';

-- ------------------------------------------------------------------
-- 2. Manutenção automática de 'atualizado_em'
-- ------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_atualizar_timestamp()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.atualizado_em := now();
    RETURN NEW;
END;
$$;

CREATE TRIGGER tg_usuario_timestamp
    BEFORE UPDATE ON usuario
    FOR EACH ROW EXECUTE FUNCTION fn_atualizar_timestamp();

CREATE TRIGGER tg_perfil_idoso_timestamp
    BEFORE UPDATE ON perfil_idoso
    FOR EACH ROW EXECUTE FUNCTION fn_atualizar_timestamp();

CREATE TRIGGER tg_perfil_cuidador_timestamp
    BEFORE UPDATE ON perfil_cuidador
    FOR EACH ROW EXECUTE FUNCTION fn_atualizar_timestamp();

CREATE TRIGGER tg_vinculo_timestamp
    BEFORE UPDATE ON vinculo_cuidado
    FOR EACH ROW EXECUTE FUNCTION fn_atualizar_timestamp();

CREATE TRIGGER tg_medicamento_timestamp
    BEFORE UPDATE ON medicamento
    FOR EACH ROW EXECUTE FUNCTION fn_atualizar_timestamp();

-- ------------------------------------------------------------------
-- 3. Integridade: o usuário vinculado a um perfil deve ter o 'tipo' correto
-- ------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_exige_tipo_usuario()
RETURNS trigger
LANGUAGE plpgsql
AS $$
DECLARE
    v_tipo tipo_usuario;
BEGIN
    SELECT tipo INTO v_tipo FROM usuario WHERE id = NEW.usuario_id;
    IF v_tipo IS DISTINCT FROM TG_ARGV[0]::tipo_usuario THEN
        RAISE EXCEPTION 'Usuario % deve ser do tipo % para este perfil (atual: %)',
            NEW.usuario_id, TG_ARGV[0], v_tipo;
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER tg_valida_perfil_idoso
    BEFORE INSERT OR UPDATE ON perfil_idoso
    FOR EACH ROW EXECUTE FUNCTION fn_exige_tipo_usuario('IDOSO');

CREATE TRIGGER tg_valida_perfil_cuidador
    BEFORE INSERT OR UPDATE ON perfil_cuidador
    FOR EACH ROW EXECUTE FUNCTION fn_exige_tipo_usuario('CUIDADOR');

-- ------------------------------------------------------------------
-- 4. Auditoria genérica (tabelas críticas, sem dados sensíveis cifrados)
-- ------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_auditar()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO log_auditoria (acao, entidade, entidade_id, dados_novos)
        VALUES ('INSERCAO', TG_TABLE_NAME, (to_jsonb(NEW) ->> 'id'), to_jsonb(NEW));
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO log_auditoria (acao, entidade, entidade_id, dados_antigos, dados_novos)
        VALUES ('ATUALIZACAO', TG_TABLE_NAME, (to_jsonb(NEW) ->> 'id'), to_jsonb(OLD), to_jsonb(NEW));
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO log_auditoria (acao, entidade, entidade_id, dados_antigos)
        VALUES ('EXCLUSAO', TG_TABLE_NAME, (to_jsonb(OLD) ->> 'id'), to_jsonb(OLD));
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$;

-- Auditamos vínculos, medicação, cronograma, adesão e assinatura.
-- NÃO auditamos checkin_humor / interacao_ia: contêm dados sensíveis cifrados
-- (minimização de dados — princípio da LGPD).
CREATE TRIGGER tg_auditoria_vinculo
    AFTER INSERT OR UPDATE OR DELETE ON vinculo_cuidado
    FOR EACH ROW EXECUTE FUNCTION fn_auditar();

CREATE TRIGGER tg_auditoria_medicamento
    AFTER INSERT OR UPDATE OR DELETE ON medicamento
    FOR EACH ROW EXECUTE FUNCTION fn_auditar();

CREATE TRIGGER tg_auditoria_cronograma
    AFTER INSERT OR UPDATE OR DELETE ON cronograma_medicacao
    FOR EACH ROW EXECUTE FUNCTION fn_auditar();

CREATE TRIGGER tg_auditoria_adesao
    AFTER INSERT OR UPDATE OR DELETE ON registro_adesao
    FOR EACH ROW EXECUTE FUNCTION fn_auditar();

CREATE TRIGGER tg_auditoria_assinatura
    AFTER INSERT OR UPDATE OR DELETE ON assinatura
    FOR EACH ROW EXECUTE FUNCTION fn_auditar();
