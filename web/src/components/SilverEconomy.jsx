// Seção 2 — Público 60+ & Silver Economy: dados e justificativas.
const dados = [
  { numero: 'R$ 1,8 tri', texto: 'movimentados por ano pela economia prateada no Brasil.' },
  { numero: '60+', texto: 'público em adaptação emocional ou pós-tratamento (AVC, diabetes).' },
  { numero: 'Baixa adesão', texto: 'ao tratamento é problema crítico, agravado por apps complexos.' },
  { numero: 'Sergipe', texto: 'com envelhecimento acelerado e demanda por soluções afetuosas.' },
]

export default function SilverEconomy() {
  return (
    <section id="silver" className="secao secao-silver">
      <div className="container">
        <h2>Por que a Silver Economy precisa de afeto</h2>
        <p className="secao-intro">
          O envelhecimento populacional traz solidão, isolamento e dificuldade de adaptação após
          tratamentos. Do outro lado, famílias vivem a ansiedade de não saber se o remédio foi
          tomado. O Sénior Afeto nasce para conectar os dois lados com gentileza.
        </p>

        <div className="cards-numeros">
          {dados.map((d) => (
            <div className="card-numero" key={d.numero}>
              <div className="card-numero-valor">{d.numero}</div>
              <p>{d.texto}</p>
            </div>
          ))}
        </div>

        <div className="personas">
          <article className="persona">
            <h3>Dona Neide, 67 anos</h3>
            <p>
              Quer manter a autonomia, mas esquece horários e não suporta telas pequenas nem a
              sensação de ser vigiada. Precisa de botões grandes, voz e acolhimento sem julgamento.
            </p>
          </article>
          <article className="persona">
            <h3>Roberto, 42 anos (filho)</h3>
            <p>
              Trabalha o dia todo e vive ansioso por não saber como a mãe está. Precisa de um
              painel discreto de humor e adesão — e de um jeito fácil de mandar carinho.
            </p>
          </article>
        </div>
      </div>
    </section>
  )
}
