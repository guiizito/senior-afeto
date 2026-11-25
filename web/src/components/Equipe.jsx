import { equipe, orientador } from '../data/equipe.js'

// Seção 5 — Identificação da Equipe (destaque para a liderança).
export default function Equipe() {
  function iniciais(nome) {
    return nome.split(' ').filter(Boolean).slice(0, 2).map((p) => p[0]).join('').toUpperCase()
  }

  return (
    <section id="equipe" className="secao secao-equipe">
      <div className="container">
        <h2>Quem faz o Sénior Afeto</h2>
        <p className="secao-intro">
          Projeto do 4º período de Análise e Desenvolvimento de Sistemas — UNINASSAU Aracaju.
          Orientação: <strong>{orientador}</strong>.
        </p>

        <div className="cards-equipe">
          {equipe.map((p) => (
            <article className={`card-pessoa${p.lider ? ' card-pessoa-lider' : ''}`} key={p.matricula}>
              <div className="avatar" aria-hidden="true">{iniciais(p.nome)}</div>
              <div className="card-pessoa-info">
                <h3>{p.nome}</h3>
                {p.lider && <span className="selo-lider">Líder da equipe</span>}
                <p className="papel">{p.papel}</p>
                <p className="descricao">{p.descricao}</p>
                <p className="matricula">Matrícula {p.matricula}</p>
              </div>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
