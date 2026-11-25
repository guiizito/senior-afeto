// Seção 4 — Política de Governança & Repositório (LGPD + GitHub + stack).
const REPO_URL = 'https://github.com/senior-afeto/senior-afeto' // ajustar para o repositório real

const itensLgpd = [
  {
    titulo: 'Criptografia de ponta a ponta',
    texto: 'Humor, relatos e dados de saúde são cifrados em repouso (pgcrypto no PostgreSQL).',
  },
  {
    titulo: 'Acesso restrito',
    texto: 'Só o cuidador previamente autorizado pelo idoso visualiza os relatórios.',
  },
  {
    titulo: 'Anonimização para a IA',
    texto: 'Nenhum identificador pessoal trafega para a API do Gemini — apenas o contexto necessário.',
  },
]

export default function Governanca() {
  return (
    <section id="governanca" className="secao secao-governanca">
      <div className="container">
        <h2>Governança & Privacidade</h2>
        <p className="secao-intro">
          Lidamos com dados sensíveis de saúde, então a privacidade é parte do produto — em
          conformidade com a LGPD (Lei 13.709/2018).
        </p>

        <div className="cards-lgpd">
          {itensLgpd.map((i) => (
            <div className="card-lgpd" key={i.titulo}>
              <h3>{i.titulo}</h3>
              <p>{i.texto}</p>
            </div>
          ))}
        </div>

        <div className="governanca-extra">
          <div className="stack">
            <h3>Stack tecnológica</h3>
            <ul>
              <li>Mobile: React Native</li>
              <li>Web: React</li>
              <li>Back-end: Java · Spring Boot</li>
              <li>Banco: PostgreSQL</li>
              <li>IA: Google Gemini (API)</li>
            </ul>
          </div>
          <div className="repo">
            <h3>Transparência</h3>
            <p>
              Fluxo de trabalho com GitFlow, Pull Requests com code review e gestão ágil em
              Kanban. Código e documentação abertos no repositório do projeto.
            </p>
            <a href={REPO_URL} className="botao botao-secundario" target="_blank" rel="noreferrer">
              Ver repositório no GitHub ↗
            </a>
          </div>
        </div>
      </div>
    </section>
  )
}
