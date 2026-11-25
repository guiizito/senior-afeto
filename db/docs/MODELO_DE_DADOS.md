# Sénior Afeto — Modelo de Dados (PostgreSQL)

**Camada:** Banco de Dados & Infraestrutura
**Responsável:** Guilherme Teixeira

Documento técnico do banco de dados relacional do Sénior Afeto: visão geral,
diagrama entidade-relacionamento, dicionário de dados, decisões de normalização
e medidas de conformidade com a LGPD.

---

## 1. Visão geral

O modelo cobre os processos centrais do produto:

1. **Contas e papéis** — idosos e cuidadores, com atributos próprios de cada papel.
2. **Vínculo e autorização** — quais cuidadores podem acompanhar quais idosos (LGPD).
3. **Medicação e adesão** — medicamentos, horários, dias da semana e log de cada dose.
4. **Humor e IA** — check-ins diários e interações com a IA generativa (Gemini).
5. **Recompensas familiares** — áudios/fotos enviados pela família.
6. **Negócio e conformidade** — planos, assinaturas, consentimentos e auditoria.

---

## 2. Diagrama Entidade-Relacionamento

```mermaid
erDiagram
    usuario ||--o| perfil_idoso    : especializa
    usuario ||--o| perfil_cuidador : especializa
    perfil_idoso    ||--o{ condicao_saude      : possui
    perfil_idoso    ||--o{ contato_emergencia  : possui
    perfil_idoso    ||--o{ vinculo_cuidado     : "é cuidado em"
    perfil_cuidador ||--o{ vinculo_cuidado     : acompanha
    perfil_idoso    ||--o{ medicamento         : toma
    medicamento     ||--o{ cronograma_medicacao: tem
    cronograma_medicacao ||--o{ cronograma_dia : "repete em"
    cronograma_medicacao ||--o{ registro_adesao: gera
    perfil_idoso    ||--o{ atividade            : cumpre
    usuario         ||--o{ atividade            : cadastra
    perfil_idoso    ||--o{ checkin_humor        : registra
    perfil_idoso    ||--o{ interacao_ia         : conversa
    checkin_humor   ||--o{ interacao_ia         : origina
    interacao_ia    ||--o{ alerta_seguranca     : dispara
    perfil_idoso    ||--o{ alerta_seguranca     : refere
    perfil_cuidador ||--o{ recompensa_familiar  : envia
    perfil_idoso    ||--o{ recompensa_familiar  : recebe
    perfil_cuidador ||--o{ assinatura           : assina
    plano           ||--o{ assinatura           : classifica
    usuario         ||--o{ consentimento_lgpd   : concede
```

---

## 3. Dicionário de dados (resumo)

### Contas e papéis

| Tabela | Finalidade | Destaques |
|---|---|---|
| `usuario` | Conta de acesso (base) | `tipo` (IDOSO/CUIDADOR), e-mail único, `senha_hash` (bcrypt) |
| `perfil_idoso` | Dados do idoso | flags de acessibilidade; `observacoes_saude` **cifrada** |
| `condicao_saude` | Condições do idoso (1:N) | elimina campo multivalorado |
| `perfil_cuidador` | Dados do cuidador | `parentesco` |
| `vinculo_cuidado` | N:N idoso↔cuidador | `status` de autorização (controle de acesso LGPD) |
| `contato_emergencia` | Contatos para alertas | `prioridade` |

### Medicação e adesão

| Tabela | Finalidade | Destaques |
|---|---|---|
| `medicamento` | Medicamentos do idoso | `forma` (ENUM), `ativo` |
| `cronograma_medicacao` | Horários de tomada | `horario`, `quantidade` |
| `cronograma_dia` | Dias da semana (0–6) | PK composta; normaliza dias |
| `registro_adesao` | Log de cada dose | `status` (ENUM); `UNIQUE(cronograma, momento)`; CHECK confirmação |

### Rotina de atividades

| Tabela | Finalidade | Destaques |
|---|---|---|
| `atividade` | Compromissos da rotina (caminhada, consulta, ligação) | `status` (ENUM `status_atividade`); `horario` nulo = "qualquer hora"; CHECK de título e de conclusão; trigger carimba `concluida_em` |

A atividade é a contrapartida não-medicamentosa da adesão: o idoso cadastra o
compromisso no app e o conclui em um toque, e o cuidador acompanha o
cumprimento pela `vw_rotina_semanal`. O campo `criada_por` registra quem
cadastrou — o próprio idoso ou um cuidador vinculado —, o que preserva a
autonomia do idoso sem impedir o apoio da família.

### Humor, IA e alertas

| Tabela | Finalidade | Destaques |
|---|---|---|
| `checkin_humor` | Humor diário (1–5) | `origem` (ENUM); `transcricao` **cifrada** |
| `interacao_ia` | Conversas com Gemini | `entrada` **cifrada**; `modelo`, tokens |
| `alerta_seguranca` | Relatos de crise | `nivel` (ENUM); `resolvido` |

### Recompensas, negócio e conformidade

| Tabela | Finalidade | Destaques |
|---|---|---|
| `recompensa_familiar` | Áudios/fotos da família | `tipo` (ENUM); `visto_em` |
| `plano` | Planos Freemium/Premium | `codigo` único; `preco_mensal` |
| `assinatura` | Assinatura do cuidador | `status` (ENUM); período |
| `consentimento_lgpd` | Consentimentos por finalidade | `versao_termo`; `revogado_em` |
| `log_auditoria` | Trilha de auditoria | preenchida por trigger; `jsonb` |

### Views (dashboard do cuidador)

| View | Entrega |
|---|---|
| `vw_vinculo_autorizado` | Pares idoso↔cuidador ativos (controle de acesso) |
| `vw_adesao_semanal` | % de adesão medicamentosa dos últimos 7 dias |
| `vw_humor_semanal` | Média do índice de humor dos últimos 7 dias |
| `vw_doses_do_dia` | Doses previstas para hoje (lembretes) |
| `vw_atividades_do_dia` | Agenda de atividades de hoje (app do idoso) |
| `vw_rotina_semanal` | % de atividades cumpridas nos últimos 7 dias |

---

## 4. Normalização (3ª Forma Normal)

- **1FN** — sem grupos repetidos: dias da semana ficam em `cronograma_dia`; condições
  de saúde em `condicao_saude`; contatos em `contato_emergencia`.
- **2FN** — todos os atributos dependem da chave inteira. Em tabelas com PK composta
  (`cronograma_dia`) não há atributos parciais.
- **3FN** — sem dependências transitivas: atributos específicos de papel ficam em
  `perfil_idoso`/`perfil_cuidador` (especialização), e não em `usuario`, evitando
  colunas nulas por natureza do papel.
- **Domínios fechados** — estados e categorias usam `ENUM`, garantindo integridade de
  valores sem tabelas de domínio extra.
- **Integridade referencial** — todas as FKs com `ON DELETE CASCADE`/`SET NULL`
  coerentes; `UNIQUE` em e-mail e no vínculo; `CHECK` em datas, faixas e confirmação.

---

## 5. Conformidade com a LGPD (Lei 13.709/2018)

| Medida | Implementação no banco |
|---|---|
| **Criptografia de dados sensíveis** | Colunas `bytea` cifradas via `pgcrypto` (`lgpd_cifrar`/`lgpd_decifrar`): observações de saúde, transcrição de humor e entrada da IA. |
| **Chave fora do banco** | A chave é lida de `app.chave_lgpd` (parâmetro de sessão definido pela aplicação a partir de um cofre de segredos). |
| **Acesso restrito** | `vinculo_cuidado` + `vw_vinculo_autorizado`: só cuidador autorizado acessa dados do idoso. |
| **Minimização** | Tabelas com dado sensível (`checkin_humor`, `interacao_ia`) **não** são auditadas no `log_auditoria`, evitando duplicar conteúdo sensível. |
| **Consentimento** | `consentimento_lgpd` registra finalidade, versão do termo e revogação. |
| **Rastreabilidade** | `log_auditoria` guarda INSERT/UPDATE/DELETE das tabelas críticas. |

> **Anonimização para a IA:** os identificadores pessoais não trafegam para a API do
> Gemini — o back-end envia apenas o contexto necessário, e a entrada é armazenada
> cifrada neste banco.

---

## 6. Como validar rapidamente

```sql
-- Após rodar run_all.sql:
SET app.chave_lgpd = 'chave-demo-NAO-usar-em-producao';

SELECT * FROM vw_adesao_semanal;     -- deve mostrar ~93% para a losartana + metformina
SELECT * FROM vw_humor_semanal;      -- média de humor dos últimos dias
SELECT lgpd_decifrar(transcricao) FROM checkin_humor WHERE transcricao IS NOT NULL;  -- decifra
SELECT entidade, acao, count(*) FROM log_auditoria GROUP BY 1, 2;  -- trilha de auditoria

SELECT * FROM vw_atividades_do_dia;  -- agenda de hoje (sem horário vai para o fim)
SELECT * FROM vw_rotina_semanal;     -- deve mostrar ~73% de atividades cumpridas
```

### Verificação executada (24/11/2026, PostgreSQL 16.4)

| Prova | Resultado |
|---|---|
| `run_all.sql` completo (V1–V6 + S1–S2) | sem erros |
| `vw_atividades_do_dia` | 3 linhas, com a atividade sem horário no fim da lista |
| `vw_rotina_semanal` | 15 previstas / 11 concluídas = **73,3%** |
| Trigger `tg_atividade_conclusao` | carimbou `concluida_em` ao concluir e o limpou ao reabrir |
| CHECK `ck_atividade_titulo` | rejeitou título de 1 caractere |
| FK `atividade_idoso_id_fkey` | rejeitou idoso inexistente |
| Auditoria | 15 registros de `atividade` em `log_auditoria` |
| Hibernate `ddl-auto: validate` | back-end subiu sem divergência de mapeamento |
