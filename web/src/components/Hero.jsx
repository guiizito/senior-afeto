// Seção 1 — Hero: proposta de valor + chamadas para ação (CTA).
export default function Hero() {
  return (
    <section id="inicio" className="hero">
      <div className="container hero-inner">
        <div className="hero-texto">
          <p className="hero-tag">MVP Silver Economy · UNINASSAU Aracaju</p>
          <h1>
            Cuidado com <span className="destaque">afeto</span> para quem tem 60+
          </h1>
          <p className="hero-sub">
            O Sénior Afeto une lembretes afetuosos de medicação, uma IA empática que acolhe de
            verdade e um painel discreto para a família acompanhar sem vigiar. Autonomia para o
            idoso, tranquilidade para quem ama.
          </p>
          <div className="hero-ctas">
            <a href="#assistente" className="botao botao-primario">Testar o assistente</a>
            <a href="#silver" className="botao botao-secundario">Conhecer a proposta</a>
          </div>
          <ul className="hero-selos" aria-label="Diferenciais">
            <li>✔️ Acessível (voz, alto contraste, 1 toque)</li>
            <li>✔️ IA acolhedora, nunca punitiva</li>
            <li>✔️ Privacidade por padrão (LGPD)</li>
          </ul>
        </div>

        <div className="hero-cartao" aria-hidden="false">
          <div className="telefone">
            <div className="telefone-topo">09:00 · Hora do remédio 💊</div>
            <div className="telefone-balao">
              Bom dia, Dona Neide! Que tal tomar a <strong>Losartana</strong> com um
              copo d'água? Você está indo muito bem. 💛
            </div>
            <button className="telefone-confirmar">Tomei! ✔️</button>
            <div className="telefone-humor">
              <span>Como você está hoje?</span>
              <div className="humor-icones" role="img" aria-label="Opções de humor">
                😔 🙂 😀
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
