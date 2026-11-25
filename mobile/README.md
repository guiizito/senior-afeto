# Sénior Afeto — App Mobile (React Native / Expo)

**Projeto:** 1º MVP Tópicos Integradores – Silver Economy (Edital nº 02/2026 — UNINASSAU Aracaju)
**Camada:** Front-end Mobile (jornada do idoso)
**Stack:** React Native + Expo (SDK 51)

App mobile do idoso (60+), com **alta acessibilidade** (botões grandes, fontes ampliadas, alto
contraste, rótulos para leitor de tela) e os fluxos centrais do produto.

---

## Telas (jornada do idoso)

| Aba | Tela | O que faz |
|---|---|---|
| 🏠 Início | `HomeScreen` | Lembretes de medicação do dia + **confirmação em 1 toque**, e a **rotina de atividades** (cadastro e conclusão) |
| 💬 Como estou | `HumorScreen` | **Check-in de humor** por carinhas + relato opcional → resposta acolhedora da **IA** |
| 💚 Família | `FamiliaScreen` | Recompensas afetuosas (fotos, áudios e mensagens) recebidas da família |

**Adicionar atividade:** no fim da tela inicial, o botão "➕ Adicionar atividade" abre um
formulário de dois campos — o que fazer e, opcionalmente, a que horas. O horário se formata
sozinho enquanto a pessoa digita (`1430` → `14:30`) e usa teclado numérico, para evitar o
atrito de digitar os dois-pontos. Sem back-end, as atividades ficam em memória; com
`EXPO_PUBLIC_API_URL`, vão para `/api/idosos/{id}/atividades`.

Acessibilidade: área de toque ≥ 64px, `accessibilityRole`/`accessibilityLabel` em todos os
controles, estados `selected`, tipografia grande e contraste alto por padrão.

---

## Como rodar

```bash
npm install
npx expo start
```

Abra no celular com o app **Expo Go** (escaneie o QR code), ou rode em emulador:

```bash
npx expo start --android   # ou --ios
```

---

## Integração com o back-end (opcional)

O app funciona **offline** para a demonstração (dados e respostas locais). Para usar a API real
do Sénior Afeto (Spring Boot + Gemini), crie um `.env`:

```bash
cp .env.example .env
# EXPO_PUBLIC_API_URL=http://SEU_IP_LOCAL:8080
```

> Use o **IP da máquina na rede** (ex.: 192.168.x.x), não `localhost` — o celular precisa
> enxergar o servidor. Em qualquer falha de rede, o app cai automaticamente para o modo local,
> garantindo a apresentação.

---

## Teste de integração com a API

```bash
npm run test:api                                   # back-end em localhost:8080
API_URL=http://192.168.0.10:8080 npm run test:api  # back-end em outra máquina
```

`tests/integracao-api.mjs` importa o **próprio** `src/services/api.js` e faz o ciclo completo
contra o back-end: lista a agenda, cadastra, conclui, relê, remove, e confere que as doses vêm
com nome, dosagem e horário. Sai com código 0 (tudo ok) ou 1 (alguma falha).

Ele também detecta o falso positivo mais perigoso: como o app cai para o modo offline em qualquer
falha de rede, o teste verifica se o id devolvido é um UUID — o modo offline gera ids curtos como
`a3`. Se essa verificação falhar, nada foi testado contra o servidor de verdade.

Requer o banco e o back-end no ar (ver `senior-afeto-db/docs/COMO_TESTAR.md`).

---

## Estrutura

```
senior-afeto-mobile/
├── App.js                    # navegação por abas (SafeAreaProvider + rodapé com área segura)
├── app.json / babel.config.js
├── src/
│   ├── theme.js              # cores e tipografia (acessível)
│   ├── services/api.js       # back-end real ou fallback local
│   ├── components/
│   │   ├── BotaoGrande.js
│   │   └── NovaAtividade.js  # campo de cadastro de atividade
│   └── screens/
│       ├── HomeScreen.js     # doses + rotina de atividades
│       ├── HumorScreen.js
│       └── FamiliaScreen.js
└── tests/
    └── integracao-api.mjs    # teste do serviço contra o back-end real
```

> Observação (edital): autoria por commits/PRs individuais. Esta base da camada Mobile é
> responsabilidade de Hariel Fernando. A camada de Banco de Dados & Infraestrutura (Guilherme
> Teixeira) está em `senior-afeto-db`.
