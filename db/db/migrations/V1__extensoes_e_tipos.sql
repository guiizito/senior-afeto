-- =====================================================================
-- Sénior Afeto | V1 — Extensões e Tipos (ENUM)
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
-- =====================================================================

-- pgcrypto fornece gen_random_uuid() e as funções de criptografia simétrica
-- (pgp_sym_encrypt / pgp_sym_decrypt) usadas para proteger dados sensíveis (LGPD).
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ------------------------------------------------------------------
-- Tipos enumerados: garantem domínios fechados e integridade de valores
-- ------------------------------------------------------------------

-- Papel do usuário na plataforma
DO $$ BEGIN
    CREATE TYPE tipo_usuario AS ENUM ('IDOSO', 'CUIDADOR');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Situação do vínculo entre cuidador e idoso
DO $$ BEGIN
    CREATE TYPE status_vinculo AS ENUM ('PENDENTE', 'ATIVO', 'REVOGADO');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Forma farmacêutica do medicamento
DO $$ BEGIN
    CREATE TYPE forma_medicamento AS ENUM
        ('COMPRIMIDO', 'CAPSULA', 'GOTAS', 'XAROPE', 'INJECAO', 'ADESIVO', 'OUTRO');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Situação de cada dose prevista (log de adesão)
DO $$ BEGIN
    CREATE TYPE status_adesao AS ENUM ('PENDENTE', 'CONFIRMADO', 'ATRASADO', 'PERDIDO');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Origem do check-in de humor
DO $$ BEGIN
    CREATE TYPE origem_checkin AS ENUM ('AUDIO', 'TEXTO', 'ICONE');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Tipo de "pílula afetuosa" enviada pela família
DO $$ BEGIN
    CREATE TYPE tipo_recompensa AS ENUM ('AUDIO', 'FOTO', 'TEXTO');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Situação da assinatura (modelo Freemium / Premium)
DO $$ BEGIN
    CREATE TYPE status_assinatura AS ENUM ('TESTE', 'ATIVA', 'CANCELADA', 'INADIMPLENTE');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Nível de um alerta de segurança disparado pela IA
DO $$ BEGIN
    CREATE TYPE nivel_alerta AS ENUM ('BAIXO', 'MEDIO', 'ALTO', 'CRITICO');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;
