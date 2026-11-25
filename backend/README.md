# Sénior Afeto — Back-end (Java Spring Boot)

**Projeto:** 1º MVP Tópicos Integradores – Silver Economy (Edital nº 02/2026 — UNINASSAU Aracaju)
**Camada:** Back-end & Integração de IA
**Base:** consome o banco PostgreSQL do projeto `senior-afeto-db` (mesmas migrações Flyway)

API REST do Sénior Afeto, em **Java 17 + Spring Boot 3 + Hibernate (JPA)**, com integração à
**IA generativa do Google Gemini** (requisito obrigatório do edital, item 6.2.1) e criptografia
de dados sensíveis conforme a LGPD.

---

## Stack e arquitetura

- **Spring Boot 3.3** (web, data-jpa, validation)
- **Hibernate 6** com mapeamento de `ENUM` nativos do PostgreSQL e `@ColumnTransformer`
  para cifrar/decifrar colunas sensíveis de forma transparente
- **Flyway** aplica as migrações `V1..V5` (iguais às do projeto de banco)
- **RestClient** para chamar a API do Gemini
- Padrão em camadas: `controller → service → repository → domain`

---

## Pré-requisitos

- JDK 17+
- Maven 3.9+
- PostgreSQL 14+ com um banco criado (ex.: `senior_afeto`)

---

## Configuração (variáveis de ambiente)

| Variável | Finalidade | Padrão |
|---|---|---|
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/senior_afeto` |
| `DB_USER` / `DB_PASSWORD` | Credenciais do banco | `postgres` / `postgres` |
| `LGPD_KEY` | Chave de criptografia LGPD (cofre de segredos) | chave demo |
| `GEMINI_API_KEY` | Chave da API do Google Gemini | *(vazio → modo demonstração)* |
| `GEMINI_MODELO` | Modelo do Gemini | `gemini-1.5-flash` |

> Sem `GEMINI_API_KEY`, a API continua funcionando e devolve uma resposta acolhedora
> padrão — útil para demonstrar o fluxo sem expor a chave.

---

## Como rodar

```bash
export DB_URL=jdbc:postgresql://localhost:5432/senior_afeto
export DB_USER=postgres
export DB_PASSWORD=postgres
export GEMINI_API_KEY=suaChaveAqui   # opcional

mvn spring-boot:run
# API em http://localhost:8080
```

O Flyway cria o schema automaticamente na primeira execução.

---

## Endpoints principais

| Método | Rota | Descrição |
|---|---|---|
| `GET`  | `/` | Status da API |
| `GET`  | `/api/idosos/{idosoId}/medicamentos` | Lista medicamentos |
| `POST` | `/api/idosos/{idosoId}/medicamentos` | Cadastra medicamento |
| `GET`  | `/api/idosos/{idosoId}/doses-hoje` | Lembretes do dia |
| `PATCH`| `/api/adesoes/{registroId}/confirmar` | Confirma dose (1 toque) |
| `POST` | `/api/idosos/{idosoId}/checkins` | **Check-in de humor + resposta da IA (Gemini)** |
| `GET`  | `/api/idosos/{idosoId}/atividades` | Agenda de atividades (parâmetro opcional `?data=AAAA-MM-DD`) |
| `POST` | `/api/idosos/{idosoId}/atividades` | Cadastra atividade da rotina |
| `PATCH`| `/api/atividades/{atividadeId}/concluir` | Conclui atividade (1 toque) |
| `PATCH`| `/api/atividades/{atividadeId}/reabrir` | Desfaz a conclusão |
| `DELETE`| `/api/atividades/{atividadeId}` | Remove da agenda (cancelamento lógico) |
| `GET`  | `/api/idosos/{idosoId}/painel` | Painel do cuidador (adesão + humor + rotina semanal) |
| `POST` | `/api/recompensas` | Envia "pílula afetuosa" (cuidador autorizado) |
| `GET`  | `/api/idosos/{idosoId}/recompensas` | Caixa de recompensas do idoso |

### Exemplo — check-in de humor com IA

```bash
curl -X POST http://localhost:8080/api/idosos/<UUID_DO_IDOSO>/checkins \
  -H "Content-Type: application/json" \
  -d '{
        "indiceHumor": 3,
        "origem": "AUDIO",
        "relato": "Hoje acordei com saudade de caminhar na praça, meio tristonho..."
      }'
```

Resposta (campo `respostaAssistente` gerado pelo Gemini):

```json
{
  "checkinId": "…",
  "interacaoId": "…",
  "indiceHumor": 3,
  "respostaAssistente": "Compreendo perfeitamente... tome um pouco de sol na janela hoje!"
}
```

---

## Segurança e LGPD

- **Criptografia transparente:** `observacoes_saude`, `transcricao` do humor e `entrada` da IA
  são cifradas no banco via `@ColumnTransformer` (funções `lgpd_cifrar`/`lgpd_decifrar`).
  O serviço `LgpdSessao` define `app.chave_lgpd` por transação.
- **Controle de acesso:** ações de cuidador exigem vínculo `ATIVO` (`vinculo_cuidado`).
- **Anonimização para a IA:** apenas o texto do relato (sem identificadores pessoais) é
  enviado ao Gemini; o System Prompt veta diagnósticos e prescrições.

---

## Observação sobre entrega (edital)

Este back-end foi escrito como **base técnica** do projeto. No MVP, a autoria do código é
atribuída por commits/PRs individuais (item 3.6.2 do edital) — o líder/responsável de back-end
(Carlos Gabriel) deve conduzir os commits desta camada. A camada de **Banco de Dados &
Infraestrutura** (responsabilidade de Guilherme Teixeira) está no projeto `senior-afeto-db`.
