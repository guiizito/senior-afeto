# Sénior Afeto — Banco de Dados (PostgreSQL)

**Projeto:** 1º MVP Tópicos Integradores – Silver Economy (Edital nº 02/2026 — UNINASSAU Aracaju)
**Camada:** Banco de Dados & Infraestrutura
**Responsável:** Guilherme Teixeira

Modelagem relacional **normalizada (3ª Forma Normal)** do aplicativo *Sénior Afeto* — app de
acolhimento emocional, adesão medicamentosa e monitoramento passivo para idosos (60+) e seus
cuidadores. Este repositório contém os **scripts de criação e migração** do PostgreSQL, com
integridade referencial, **criptografia de dados sensíveis (LGPD)**, triggers de auditoria e
views de relatório para o dashboard do cuidador.

---

## Stack

- **SGBD:** PostgreSQL 14+ (testado conceitualmente para 13+)
- **Extensão:** `pgcrypto` (UUIDs e criptografia simétrica de colunas sensíveis)
- **Padrão de migração:** scripts versionados `Vn__descricao.sql` (compatível com Flyway)

---

## Estrutura

```
senior-afeto-db/
├── README.md
├── db/
│   ├── migrations/
│   │   ├── V1__extensoes_e_tipos.sql      -- extensões + tipos ENUM
│   │   ├── V2__schema_core.sql            -- tabelas, PKs, FKs e constraints
│   │   ├── V3__indices.sql                -- índices de desempenho
│   │   ├── V4__funcoes_e_triggers.sql     -- timestamps, auditoria, LGPD, integridade
│   │   ├── V5__views_relatorios.sql       -- views do dashboard do cuidador
│   │   └── V6__atividades.sql             -- rotina de atividades do idoso
│   ├── seeds/
│   │   ├── S1__dados_demonstracao.sql     -- dados de exemplo (Dona Neide / Roberto)
│   │   └── S2__atividades_demonstracao.sql -- rotina de atividades de exemplo
│   └── run_all.sql                        -- executa tudo na ordem correta (psql)
└── docs/
    └── MODELO_DE_DADOS.md                 -- dicionário de dados + diagrama ER + notas LGPD
```

---

## Como executar

### Opção A — psql (tudo de uma vez)

```bash
# 1. Crie o banco
createdb senior_afeto

# 2. Rode o script agregador (executa migrations + seeds na ordem)
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/run_all.sql
```

### Opção B — migração por migração (recomendado para versionamento)

```bash
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/migrations/V1__extensoes_e_tipos.sql
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/migrations/V2__schema_core.sql
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/migrations/V3__indices.sql
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/migrations/V4__funcoes_e_triggers.sql
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/migrations/V5__views_relatorios.sql
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/migrations/V6__atividades.sql
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/seeds/S1__dados_demonstracao.sql
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/seeds/S2__atividades_demonstracao.sql
```

### Opção C — Flyway (Spring Boot / CI)

Copie `db/migrations/` para `src/main/resources/db/migration/` do back-end Spring Boot.
O Flyway aplica os `Vn__*.sql` automaticamente na subida da aplicação.

---

## Criptografia LGPD (importante)

Colunas sensíveis (observações de saúde, transcrição do humor, entrada enviada à IA) são
armazenadas **cifradas** (`bytea`) via `pgcrypto`. A chave simétrica é lida de um parâmetro de
sessão, que **a aplicação define a cada conexão** a partir de um cofre de segredos (Secrets
Manager / variável de ambiente na nuvem — nunca no código):

```sql
SET app.chave_lgpd = 'CHAVE_VINDA_DO_COFRE';
```

Funções auxiliares: `lgpd_cifrar(texto) → bytea` e `lgpd_decifrar(bytea) → texto`.
Em produção, use uma chave forte e rotacione-a periodicamente. A chave usada no seed é apenas
demonstrativa.

---

## Decisões de modelagem (resumo)

- **Herança por especialização:** `usuario` (conta base) → `perfil_idoso` / `perfil_cuidador`
  (atributos próprios de cada papel), garantindo 3FN sem colunas nulas supérfluas.
- **Vínculo N:N controlado:** `vinculo_cuidado` liga cuidadores a idosos com status de
  autorização — base do controle de acesso exigido pela LGPD (só cuidador autorizado vê dados).
- **Cronograma normalizado:** `medicamento` → `cronograma_medicacao` → `cronograma_dia`
  (dias da semana em tabela própria, sem campos repetidos) → `registro_adesao` (log de cada dose).
- **Integridade por trigger:** perfis validam o `tipo` do usuário; `atualizado_em` é mantido
  automaticamente; tabelas críticas são auditadas em `log_auditoria`.

Detalhes completos em [`docs/MODELO_DE_DADOS.md`](docs/MODELO_DE_DADOS.md).
