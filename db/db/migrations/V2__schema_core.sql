-- =====================================================================
-- Sénior Afeto | V2 — Schema principal (tabelas, chaves e constraints)
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Modelagem em 3ª Forma Normal. Chaves primárias em UUID (gen_random_uuid)
-- para evitar enumeração sequencial de registros de saúde.
-- =====================================================================

-- ------------------------------------------------------------------
-- 1. USUÁRIOS (conta base) e especializações por papel
-- ------------------------------------------------------------------

CREATE TABLE usuario (
    id              uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    tipo            tipo_usuario NOT NULL,
    nome_completo   text         NOT NULL,
    email           text         NOT NULL,
    senha_hash      text         NOT NULL,              -- hash bcrypt gerado pela aplicação
    telefone        text,
    data_nascimento date,
    ativo           boolean      NOT NULL DEFAULT true,
    criado_em       timestamptz  NOT NULL DEFAULT now(),
    atualizado_em   timestamptz  NOT NULL DEFAULT now(),
    CONSTRAINT uq_usuario_email      UNIQUE (email),
    CONSTRAINT ck_usuario_email      CHECK (position('@' in email) > 1),
    CONSTRAINT ck_usuario_nascimento CHECK (data_nascimento IS NULL OR data_nascimento < current_date)
);
COMMENT ON TABLE usuario IS 'Conta de acesso. Especializada em perfil_idoso ou perfil_cuidador.';

-- Idoso: atributos de acessibilidade e observações de saúde (sensível → cifrado)
CREATE TABLE perfil_idoso (
    usuario_id         uuid        PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE,
    usa_alto_contraste boolean     NOT NULL DEFAULT true,
    usa_fonte_ampliada boolean     NOT NULL DEFAULT true,
    usa_comandos_voz   boolean     NOT NULL DEFAULT true,
    observacoes_saude  bytea,          -- LGPD: cifrado via lgpd_cifrar()
    criado_em          timestamptz NOT NULL DEFAULT now(),
    atualizado_em      timestamptz NOT NULL DEFAULT now()
);
COMMENT ON COLUMN perfil_idoso.observacoes_saude IS 'Dado sensível de saúde — armazenado cifrado (pgcrypto).';

-- Condições de saúde do idoso (1:N — AVC, diabetes, etc.) — evita campo multivalorado
CREATE TABLE condicao_saude (
    id        uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id  uuid        NOT NULL REFERENCES perfil_idoso(usuario_id) ON DELETE CASCADE,
    descricao text        NOT NULL,
    criado_em timestamptz NOT NULL DEFAULT now()
);

-- Cuidador/Familiar
CREATE TABLE perfil_cuidador (
    usuario_id    uuid        PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE,
    parentesco    text,                                  -- ex.: "Filho(a)", "Neto(a)"
    criado_em     timestamptz NOT NULL DEFAULT now(),
    atualizado_em timestamptz NOT NULL DEFAULT now()
);

-- Vínculo N:N cuidador <-> idoso, com autorização (base do controle de acesso LGPD)
CREATE TABLE vinculo_cuidado (
    id             uuid           PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id       uuid           NOT NULL REFERENCES perfil_idoso(usuario_id)    ON DELETE CASCADE,
    cuidador_id    uuid           NOT NULL REFERENCES perfil_cuidador(usuario_id) ON DELETE CASCADE,
    status         status_vinculo NOT NULL DEFAULT 'PENDENTE',
    autorizado_em  timestamptz,
    criado_em      timestamptz    NOT NULL DEFAULT now(),
    atualizado_em  timestamptz    NOT NULL DEFAULT now(),
    CONSTRAINT uq_vinculo UNIQUE (idoso_id, cuidador_id)
);
COMMENT ON TABLE vinculo_cuidado IS 'Autorização do idoso para um cuidador acompanhar seus dados (LGPD).';

-- Contatos de emergência do idoso (acionados em alertas críticos)
CREATE TABLE contato_emergencia (
    id         uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id   uuid        NOT NULL REFERENCES perfil_idoso(usuario_id) ON DELETE CASCADE,
    nome       text        NOT NULL,
    telefone   text        NOT NULL,
    parentesco text,
    prioridade smallint    NOT NULL DEFAULT 1 CHECK (prioridade >= 1),
    criado_em  timestamptz NOT NULL DEFAULT now()
);

-- ------------------------------------------------------------------
-- 2. MEDICAÇÃO e ADESÃO
-- ------------------------------------------------------------------

CREATE TABLE medicamento (
    id            uuid              PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id      uuid              NOT NULL REFERENCES perfil_idoso(usuario_id) ON DELETE CASCADE,
    nome          text              NOT NULL,
    dosagem       text,                                  -- ex.: "50 mg"
    forma         forma_medicamento NOT NULL DEFAULT 'COMPRIMIDO',
    instrucoes    text,
    ativo         boolean           NOT NULL DEFAULT true,
    criado_em     timestamptz       NOT NULL DEFAULT now(),
    atualizado_em timestamptz       NOT NULL DEFAULT now()
);

-- Horário de tomada (um medicamento pode ter vários horários no dia)
CREATE TABLE cronograma_medicacao (
    id            uuid          PRIMARY KEY DEFAULT gen_random_uuid(),
    medicamento_id uuid         NOT NULL REFERENCES medicamento(id) ON DELETE CASCADE,
    horario       time          NOT NULL,
    quantidade    numeric(5,2)  NOT NULL DEFAULT 1 CHECK (quantidade > 0),
    ativo         boolean       NOT NULL DEFAULT true,
    criado_em     timestamptz   NOT NULL DEFAULT now()
);

-- Dias da semana de cada horário (0=domingo ... 6=sábado) — normaliza campo multivalorado
CREATE TABLE cronograma_dia (
    cronograma_id uuid     NOT NULL REFERENCES cronograma_medicacao(id) ON DELETE CASCADE,
    dia_semana    smallint NOT NULL CHECK (dia_semana BETWEEN 0 AND 6),
    PRIMARY KEY (cronograma_id, dia_semana)
);

-- Log de cada dose prevista e sua confirmação (base das métricas de adesão)
CREATE TABLE registro_adesao (
    id               uuid          PRIMARY KEY DEFAULT gen_random_uuid(),
    cronograma_id    uuid          NOT NULL REFERENCES cronograma_medicacao(id) ON DELETE CASCADE,
    data_prevista    date          NOT NULL,
    momento_previsto timestamptz   NOT NULL,
    confirmado_em    timestamptz,
    status           status_adesao NOT NULL DEFAULT 'PENDENTE',
    criado_em        timestamptz   NOT NULL DEFAULT now(),
    CONSTRAINT uq_adesao UNIQUE (cronograma_id, momento_previsto),
    CONSTRAINT ck_adesao_confirmacao
        CHECK ( (status = 'CONFIRMADO') = (confirmado_em IS NOT NULL) )
);
COMMENT ON TABLE registro_adesao IS 'Uma linha por dose agendada; alimenta o % de adesão do dashboard.';

-- ------------------------------------------------------------------
-- 3. HUMOR, IA e ALERTAS
-- ------------------------------------------------------------------

-- Check-in diário de humor (índice 1..5). Transcrição de áudio/texto é sensível → cifrada.
CREATE TABLE checkin_humor (
    id               uuid           PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id         uuid           NOT NULL REFERENCES perfil_idoso(usuario_id) ON DELETE CASCADE,
    data_referencia  date           NOT NULL DEFAULT current_date,
    indice_humor     smallint       NOT NULL CHECK (indice_humor BETWEEN 1 AND 5),
    origem           origem_checkin NOT NULL,
    transcricao      bytea,          -- LGPD: cifrado
    criado_em        timestamptz    NOT NULL DEFAULT now()
);

-- Interação com a IA generativa (Google Gemini). Entrada do idoso é sensível → cifrada.
CREATE TABLE interacao_ia (
    id             uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id       uuid        NOT NULL REFERENCES perfil_idoso(usuario_id) ON DELETE CASCADE,
    checkin_id     uuid        REFERENCES checkin_humor(id) ON DELETE SET NULL,
    entrada        bytea,          -- LGPD: cifrado (texto/áudio transcrito anonimizado)
    resposta       text,
    modelo         text        NOT NULL DEFAULT 'gemini-1.5-flash',
    tokens_entrada integer     CHECK (tokens_entrada IS NULL OR tokens_entrada >= 0),
    tokens_saida   integer     CHECK (tokens_saida   IS NULL OR tokens_saida   >= 0),
    criado_em      timestamptz NOT NULL DEFAULT now()
);

-- Alerta de segurança (ex.: relato de crise identificado pela IA)
CREATE TABLE alerta_seguranca (
    id            uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id      uuid         NOT NULL REFERENCES perfil_idoso(usuario_id) ON DELETE CASCADE,
    interacao_id  uuid         REFERENCES interacao_ia(id) ON DELETE SET NULL,
    nivel         nivel_alerta NOT NULL,
    descricao     text,
    resolvido     boolean      NOT NULL DEFAULT false,
    resolvido_em  timestamptz,
    criado_em     timestamptz  NOT NULL DEFAULT now()
);

-- ------------------------------------------------------------------
-- 4. RECOMPENSAS FAMILIARES
-- ------------------------------------------------------------------

CREATE TABLE recompensa_familiar (
    id          uuid            PRIMARY KEY DEFAULT gen_random_uuid(),
    idoso_id    uuid            NOT NULL REFERENCES perfil_idoso(usuario_id)    ON DELETE CASCADE,
    cuidador_id uuid            NOT NULL REFERENCES perfil_cuidador(usuario_id) ON DELETE CASCADE,
    tipo        tipo_recompensa NOT NULL,
    url_midia   text,                                   -- caminho no storage de nuvem
    mensagem    text,
    enviado_em  timestamptz     NOT NULL DEFAULT now(),
    visto_em    timestamptz
);

-- ------------------------------------------------------------------
-- 5. PLANOS, ASSINATURAS e LGPD
-- ------------------------------------------------------------------

CREATE TABLE plano (
    id           uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo       text         NOT NULL UNIQUE,          -- 'FREE' | 'PREMIUM'
    nome         text         NOT NULL,
    preco_mensal numeric(10,2) NOT NULL DEFAULT 0 CHECK (preco_mensal >= 0),
    descricao    text
);

CREATE TABLE assinatura (
    id          uuid              PRIMARY KEY DEFAULT gen_random_uuid(),
    cuidador_id uuid              NOT NULL REFERENCES perfil_cuidador(usuario_id) ON DELETE CASCADE,
    plano_id    uuid              NOT NULL REFERENCES plano(id),
    status      status_assinatura NOT NULL DEFAULT 'TESTE',
    iniciada_em date              NOT NULL DEFAULT current_date,
    expira_em   date,
    criado_em   timestamptz       NOT NULL DEFAULT now(),
    CONSTRAINT ck_assinatura_periodo CHECK (expira_em IS NULL OR expira_em >= iniciada_em)
);

-- Consentimento LGPD por finalidade (Lei 13.709/2018)
CREATE TABLE consentimento_lgpd (
    id            uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id    uuid        NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    finalidade    text        NOT NULL,                 -- ex.: 'tratamento_dados_saude'
    versao_termo  text        NOT NULL,
    consentido_em timestamptz NOT NULL DEFAULT now(),
    revogado_em   timestamptz
);

-- Trilha de auditoria (preenchida por trigger em tabelas críticas)
CREATE TABLE log_auditoria (
    id            bigint      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id    uuid,                                 -- autor da ação (preenchido pela app)
    acao          text        NOT NULL,                 -- INSERCAO | ATUALIZACAO | EXCLUSAO
    entidade      text        NOT NULL,
    entidade_id   text,
    dados_antigos jsonb,
    dados_novos   jsonb,
    criado_em     timestamptz NOT NULL DEFAULT now()
);
