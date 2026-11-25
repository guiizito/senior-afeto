# Como testar a rotina de atividades — Sénior Afeto

**Camada de Banco de Dados & Infraestrutura** · Guilherme Teixeira (mat. 16034905) · 24/11/2026

Roteiro para a equipe reproduzir, na própria máquina, o que foi entregue: a migration `V6`, os
endpoints de atividade e a tela nova do app. Os comandos abaixo são os que eu realmente rodei —
se algum falhar aí, me chamem com a mensagem de erro.

---

## 0. O que você precisa

| Ferramenta | Versão usada | Para quê |
|---|---|---|
| PostgreSQL | 16.4 | banco |
| JDK | 17 | back-end |
| Maven | 3.9.9 | build do back-end |
| Node | 20+ | app mobile |
| Expo Go (celular) | — | abrir o app |

Você não precisa de tudo: dá para testar só a sua camada. As seções são independentes.

---

## 1. Banco de dados

```bash
cd senior-afeto-db

createdb senior_afeto
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/run_all.sql
```

O `run_all.sql` executa as migrations `V1` a `V6` e os seeds `S1` e `S2`, nessa ordem. Tem que
terminar sem nenhum erro, imprimindo `== Concluído. ==`.

### Confira o resultado

```sql
-- Agenda de hoje (é o que o app mostra)
SELECT titulo, horario, status FROM vw_atividades_do_dia;

-- Cumprimento da rotina na semana (é o que o painel do cuidador mostra)
SELECT idoso, atividades_previstas, atividades_concluidas, percentual_rotina
FROM vw_rotina_semanal;
```

Esperado:

- três atividades hoje — **Caminhada na praça** (07:30), **Ligar para o Roberto** (18:00) e
  **Beber água ao acordar** (sem horário, já concluída);
- a atividade **sem horário aparece por último**, não primeiro: é o "em qualquer momento do dia";
- na `vw_rotina_semanal`, **15 previstas / 11 concluídas = 73,3%**.

### Prove que as regras de integridade funcionam

As quatro consultas abaixo devem ser **recusadas pelo banco**. Se alguma passar, é bug — me avisem.

```sql
-- 1. Título curto demais (viola ck_atividade_titulo)
INSERT INTO atividade (idoso_id, titulo)
SELECT usuario_id, 'a' FROM perfil_idoso LIMIT 1;

-- 2. Idoso que não existe (viola a FK)
INSERT INTO atividade (idoso_id, titulo)
VALUES ('00000000-0000-0000-0000-000000000009', 'Atividade órfã');
```

E estas duas devem **passar**, mostrando o trigger de conclusão trabalhando sozinho:

```sql
-- Ao concluir, o banco carimba a data sozinho
UPDATE atividade SET status = 'CONCLUIDA'
WHERE titulo = 'Caminhada na praça' AND data_prevista = current_date;

SELECT status, concluida_em FROM atividade
WHERE titulo = 'Caminhada na praça' AND data_prevista = current_date;
-- concluida_em preenchido

-- Ao reabrir, ele limpa
UPDATE atividade SET status = 'PENDENTE'
WHERE titulo = 'Caminhada na praça' AND data_prevista = current_date;

SELECT status, concluida_em FROM atividade
WHERE titulo = 'Caminhada na praça' AND data_prevista = current_date;
-- concluida_em de volta para NULL
```

A auditoria também deve estar registrando:

```sql
SELECT acao, count(*) FROM log_auditoria WHERE entidade = 'atividade' GROUP BY acao;
```

---

## 2. Back-end

```bash
cd senior-afeto-backend
mvn package
```

Para subir **contra o banco que você acabou de criar pelo `run_all.sql`**, desligue o Flyway —
senão ele tenta aplicar de novo migrations que já estão lá:

```bash
DB_URL=jdbc:postgresql://localhost:5432/senior_afeto \
DB_USER=postgres DB_PASSWORD=postgres \
SPRING_FLYWAY_ENABLED=false \
java -jar target/senior-afeto-backend-0.0.1-SNAPSHOT.jar
```

> **Windows (PowerShell):** defina as variáveis antes, uma por linha
> (`$env:DB_URL="jdbc:postgresql://localhost:5432/senior_afeto"`), e depois rode o `java -jar`.

Se preferir deixar o **Flyway criar o schema**, aponte para um banco vazio e não rode o
`run_all.sql` — mas aí você fica sem os dados de demonstração dos seeds.

Subiu com `ddl-auto: validate`, ou seja: se a aplicação iniciar sem erro, o mapeamento do
Hibernate confere com as tabelas do banco. Erro de schema aparece aqui, na hora de subir.

### Exercite os endpoints

O idoso de demonstração agora tem **UUID fixo** (antes era aleatório a cada seed):

```
00000000-0000-0000-0000-000000000001
```

```bash
ID=00000000-0000-0000-0000-000000000001

# Agenda do dia
curl http://localhost:8080/api/idosos/$ID/atividades

# Agenda de outro dia (o seed tem histórico dos 6 dias anteriores)
curl "http://localhost:8080/api/idosos/$ID/atividades?data=2026-11-23"

# Cadastrar
curl -X POST http://localhost:8080/api/idosos/$ID/atividades \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Consulta na cardiologista","horario":"14:30"}'

# Concluir (use o id devolvido acima)
curl -X PATCH http://localhost:8080/api/atividades/<ID_DA_ATIVIDADE>/concluir

# Reabrir
curl -X PATCH http://localhost:8080/api/atividades/<ID_DA_ATIVIDADE>/reabrir

# Remover da agenda (cancelamento lógico)
curl -X DELETE http://localhost:8080/api/atividades/<ID_DA_ATIVIDADE>
```

Resultados esperados:

| Chamada | Esperado |
|---|---|
| `POST` válido | `201` com o JSON da atividade |
| `POST` com `"titulo":"a"` | `400` |
| `PATCH` em id inexistente | `404` |
| `DELETE` | `204`, e a atividade **some** do `GET` — mas continua no banco como `CANCELADA` |
| `GET` do painel | traz o bloco `rotina` junto de `adesao` e `humor` |

```bash
curl http://localhost:8080/api/idosos/$ID/painel
```

### Confira também as doses

Havia um bug anterior a esta entrega: o endpoint de doses não devolvia nome do medicamento,
dosagem nem horário, então os cartões do app viriam **em branco** com a API real. Já corrigido —
vale conferir que está assim:

```bash
curl http://localhost:8080/api/idosos/$ID/doses-hoje
```

Cada dose tem que vir com `medicamento`, `dosagem` e `horario` preenchidos
(`"Losartana"`, `"50 mg"`, `"09:00"`).

> **Para quem for escrever consultas nativas novas:** em `@Query(nativeQuery = true)` uma coluna
> `timestamptz` chega como `Instant`, não como `OffsetDateTime`. Se a projeção declarar
> `OffsetDateTime`, o endpoint devolve `500` com
> *"Cannot project java.time.Instant to java.time.OffsetDateTime"*. A conversão vai no DTO. Foi
> exatamente isso que quebrou o `doses-hoje` na primeira tentativa.

---

## 3. App mobile

```bash
cd senior-afeto-mobile
npm install
npx expo start
```

Abra no celular pelo **Expo Go**. Sem configurar nada, o app roda em **modo offline**, com dados
locais — já dá para testar a tela.

### Testando contra a API real

```bash
cp .env.example .env
# EXPO_PUBLIC_API_URL=http://SEU_IP_LOCAL:8080
```

Use o **IP da máquina na rede** (ex.: `192.168.0.15`), **não** `localhost` — o celular precisa
enxergar o servidor. Em qualquer falha de rede o app cai sozinho para o modo local, então, se nada
mudar na tela, provavelmente é o IP ou o firewall.

### O que olhar na tela

1. Role até o fim da tela inicial: existe a seção **Minhas atividades**, abaixo dos remédios.
2. Toque em **"+ Adicionar atividade"**. Abrem dois campos.
3. No campo de horário, digite só os números `1430` — tem que virar `14:30` sozinho, com teclado
   numérico.
4. Salve sem título: deve aparecer a mensagem de erro em letras grandes.
5. Salve com título: a atividade entra na lista, com o botão **"Já fiz! ✔️"**.
6. Conclua: o cartão fica verde, com o selo.

### Teste automático do app contra a API

Antes de abrir o app no celular, vale rodar o teste de integração. Ele importa o **próprio**
`src/services/api.js` que a tela usa — não uma cópia das chamadas — e faz o ciclo completo contra
o back-end:

```bash
cd senior-afeto-mobile
npm run test:api
```

Precisa do banco e do back-end no ar (seções 1 e 2). Se o back-end estiver em outra máquina, ou
você estiver testando pelo celular:

```bash
API_URL=http://192.168.0.10:8080 npm run test:api
```

> **Windows (PowerShell):** `$env:API_URL="http://192.168.0.10:8080"` numa linha, e
> `npm run test:api` na seguinte.

Saída esperada — **18 verificações ok, 0 falhas**:

```
Conexão
  ok   back-end responde

Atividades — ciclo completo
  ok   a agenda do dia vem como lista
  ok   cadastrar devolve um id
  ok   o título volta igual
  ok   o horário volta como HH:mm
  ok   nasce PENDENTE
  ok   o id é um UUID (ou seja: veio do banco, não do modo offline)
  ok   concluir devolve CONCLUIDA
  ok   a atividade aparece na agenda
  ok   e persistiu como CONCLUIDA
  ok   depois de remover, sai da agenda

Doses — campos que a tela exibe
  ok   a lista de doses vem preenchida
  ok   dose "Losartana" tem nome do medicamento
  ...
```

O teste sai com código **0** se tudo passar e **1** se algo falhar, então serve para rodar em CI
depois. Se o back-end estiver fora do ar, ele avisa e para já na primeira verificação, em vez de
fingir que passou.

**Por que ele existe.** O app tem um modo offline que assume o controle em qualquer falha de rede
— ótimo para a apresentação, péssimo para testar, porque esconde um back-end quebrado. Por isso o
teste confere se o id devolvido é um UUID: o modo offline gera ids curtos como `a3`. Se essa linha
falhar, o app está rodando com dados locais e **nada** foi testado de verdade.

Foi esse teste que pegou os dois bugs da entrega: os cartões de remédio sem nome e o UUID de
demonstração que não existia no banco.

### O que a tela ainda não faz

Para não gerar relato de bug à toa: o serviço do app (`src/services/api.js`) já tem
`removerAtividade`, e o back-end tem `PATCH .../reabrir`, mas **nenhum dos dois tem botão na
tela** ainda. Hoje a atividade só pode ser cadastrada e concluída pelo app. Excluir e reabrir
funcionam pela API — quem for fazer a UI disso, os endpoints estão prontos.

### O ponto que eu preciso que vocês confirmem

**O rodapé.** Ele estava sendo cortado em celular. A correção foi envolver a navegação num
`SafeAreaProvider` e calcular a altura da barra a partir da área segura do aparelho, em vez dos
68 px fixos.

Isso **só se comprova num aparelho real**, com barra de gestos — não dá para verificar no
emulador web. Então, por favor:

- [ ] os três rótulos (**Início**, **Como estou**, **Família**) aparecem inteiros, sem corte;
- [ ] nada fica por baixo da barra de gestos do celular;
- [ ] ao abrir o teclado no campo de atividade, o rodapé **some** e não cobre o campo;
- [ ] se o seu aparelho tiver notch ou tela curva, confira na horizontal também.

Mandem print se ficar estranho em algum modelo.

---

## 4. Problemas comuns

| Sintoma | Causa provável |
|---|---|
| Flyway reclama de migration já aplicada | O banco veio do `run_all.sql`; suba com `SPRING_FLYWAY_ENABLED=false` |
| `GET /atividades` devolve lista vazia | O seed `S2` não rodou, ou você usou outro UUID de idoso |
| App não muda nada ao configurar a API | `EXPO_PUBLIC_API_URL` com `localhost` em vez do IP da rede; o app caiu para o modo offline |
| Erro de porta 8080 ocupada | Outro processo Java rodando; encerre antes de subir |
| `createdb: command not found` | O `bin` do PostgreSQL não está no PATH |

---

Dúvidas sobre o banco ou a infra, falem comigo.
