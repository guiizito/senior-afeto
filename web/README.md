# Sénior Afeto — Web & Landing Page (React)

**Projeto:** 1º MVP Tópicos Integradores – Silver Economy (Edital nº 02/2026 — UNINASSAU Aracaju)
**Camada:** Front-end Web (Landing Page funcional — entregável obrigatório da 1ª etapa)
**Stack:** React 18 + Vite

Landing page funcional do Sénior Afeto, com as **5 seções exigidas** no documento do projeto e
um **módulo demonstrativo da IA empática** interativo.

---

## Seções (conforme item 6 da documentação)

1. **Hero** — proposta de valor + chamadas para ação (CTA).
2. **Público 60+ & Silver Economy** — dados de mercado e personas (Dona Neide / Roberto).
3. **Módulo Demonstrativo da IA Empática** — chat em tempo real com o assistente acolhedor.
4. **Governança & Repositório** — LGPD, stack e link para o GitHub.
5. **Identificação da Equipe** — integrantes e destaque para a liderança (Carlos Gabriel).

Extras de acessibilidade (coerentes com o produto): **aumentar/diminuir fonte**, **alto
contraste**, navegação por teclado, link "pular para o conteúdo", foco visível e `aria-live` no chat.

---

## Como rodar

```bash
npm install
npm run dev       # http://localhost:5173
```

Build de produção:

```bash
npm run build     # gera a pasta dist/
npm run preview   # serve o build localmente
```

---

## Integração com o back-end (opcional)

O módulo de IA funciona **sozinho** na landing page (simulação local com o mesmo tom do
assistente). Para conectar à API real do Gemini via back-end, crie um arquivo `.env`:

```bash
cp .env.example .env
# VITE_API_URL=http://localhost:8080
```

Com a URL definida, o chat tenta `POST {VITE_API_URL}/api/demo/assistente` e, em qualquer falha,
cai automaticamente para a simulação local — garantindo a demonstração mesmo offline.

---

## Estrutura

```
src/
├── main.jsx
├── App.jsx
├── styles.css
├── data/equipe.js          # integrantes e orientador
├── services/assistente.js  # IA: back-end real ou simulação local
└── components/
    ├── Header.jsx          # navegação + acessibilidade
    ├── Hero.jsx            # seção 1
    ├── SilverEconomy.jsx   # seção 2
    ├── DemoIA.jsx          # seção 3 (chat)
    ├── Governanca.jsx      # seção 4
    ├── Equipe.jsx          # seção 5
    └── Footer.jsx
```

> Observação (edital): a autoria do código é comprovada por commits/PRs individuais. Esta landing
> é a base da camada Web (responsável: Marcus Vinicius). A camada de Banco de Dados &
> Infraestrutura (Guilherme Teixeira) está no projeto `senior-afeto-db`.
