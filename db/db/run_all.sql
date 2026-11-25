-- =====================================================================
-- Sénior Afeto | Executor completo (psql)
-- Responsável: Guilherme Teixeira (Banco de Dados & Infraestrutura)
--
-- Uso:
--   createdb senior_afeto
--   psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/run_all.sql
--
-- Executar a partir da PASTA RAIZ do projeto (senior-afeto-db/).
-- =====================================================================

\echo '== V1: extensões e tipos =='
\i db/migrations/V1__extensoes_e_tipos.sql

\echo '== V2: schema principal =='
\i db/migrations/V2__schema_core.sql

\echo '== V3: índices =='
\i db/migrations/V3__indices.sql

\echo '== V4: funções e triggers =='
\i db/migrations/V4__funcoes_e_triggers.sql

\echo '== V5: views de relatório =='
\i db/migrations/V5__views_relatorios.sql

\echo '== V6: rotina de atividades =='
\i db/migrations/V6__atividades.sql

\echo '== S1: dados de demonstração =='
\i db/seeds/S1__dados_demonstracao.sql

\echo '== S2: atividades de demonstração =='
\i db/seeds/S2__atividades_demonstracao.sql

\echo '== Concluído. =='
