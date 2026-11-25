# Sénior Afeto

MVP da disciplina de Silver Economy — UNINASSAU.

Aplicativo de companhia e rotina para pessoas idosas, com acompanhamento por um
cuidador. Quatro camadas, cada uma numa pasta deste repositório:

| Pasta | O que é | Tecnologia |
|---|---|---|
| [`db/`](db) | Banco de dados: migrações, seeds e o modelo de dados | PostgreSQL 16 |
| [`backend/`](backend) | API REST e integração com o Gemini | Spring Boot 3.3 · Java 17 |
| [`mobile/`](mobile) | Aplicativo do idoso e do cuidador | React Native · Expo 51 |
| [`web/`](web) | Painel web | Vite · React |

Cada pasta tem o seu próprio `README.md` com os detalhes. Este arquivo é só o
ponto de partida.

---

## Subir o projeto

A ordem importa: banco, depois API, depois aplicativo.

### 1. Banco

```bash
createdb senior_afeto
psql -d senior_afeto -v ON_ERROR_STOP=1 -f db/db/run_all.sql
```

### 2. API — porta 8080

```bash
cd backend
mvn package
export DB_PASSWORD=postgres
export GEMINI_API_KEY=suaChaveAqui   # opcional: sem ela, modo demonstração
java -jar target/*.jar
```

### 3. Aplicativo

```bash
cd mobile
npm install
npx expo start
```

Abra no **Expo Go**. Sem configurar nada, roda com dados locais — dá para
apresentar sem servidor. Para falar com a API, copie o `.env.example` para
`.env` e use o **IP da máquina na rede**, nunca `localhost`.

### Teste automático

```bash
cd mobile
npm run test:api
```

Importa o mesmo serviço que as telas usam e exercita a API de verdade:
cadastra, conclui e remove uma atividade. Requer o banco e a API no ar.

Roteiro completo de testes: [`db/docs/COMO_TESTAR.md`](db/docs/COMO_TESTAR.md).

---

## O que não está versionado

`node_modules/`, `target/`, `dist/` e `.env` ficam fora de propósito (ver
[`.gitignore`](.gitignore)). As dependências voltam com `npm install` e
`mvn package`; o `.env` guarda senha de banco, chave do Gemini e o IP da sua
rede, que são diferentes em cada máquina.

Não há nenhuma credencial real neste repositório. O que parece senha é valor
padrão de desenvolvimento local (`postgres`/`postgres`) ou nome de variável de
ambiente.
