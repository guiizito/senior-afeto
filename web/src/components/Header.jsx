import { useState } from 'react'

// Cabeçalho com navegação e controles de acessibilidade (nod ao próprio produto:
// aumentar fonte e alto contraste), aplicados via atributos no <html>.
export default function Header() {
  const [contraste, setContraste] = useState(false)
  const [fonte, setFonte] = useState(0) // 0, 1, 2

  function aplicarFonte(nivel) {
    const n = Math.max(0, Math.min(2, nivel))
    setFonte(n)
    const escala = [1, 1.12, 1.25][n]
    document.documentElement.style.setProperty('--escala-fonte', escala)
  }

  function alternarContraste() {
    const novo = !contraste
    setContraste(novo)
    document.documentElement.dataset.contraste = novo ? 'alto' : ''
  }

  return (
    <header className="cabecalho">
      <div className="container cabecalho-inner">
        <a href="#inicio" className="marca" aria-label="Sénior Afeto, página inicial">
          <span className="marca-icone" aria-hidden="true">💛</span>
          <span className="marca-nome">Sénior Afeto</span>
        </a>

        <nav className="nav" aria-label="Seções">
          <a href="#silver">Silver Economy</a>
          <a href="#assistente">Assistente IA</a>
          <a href="#governanca">Governança</a>
          <a href="#equipe">Equipe</a>
        </nav>

        <div className="acessibilidade" role="group" aria-label="Acessibilidade">
          <button onClick={() => aplicarFonte(fonte - 1)} aria-label="Diminuir fonte" title="Diminuir fonte">A−</button>
          <button onClick={() => aplicarFonte(fonte + 1)} aria-label="Aumentar fonte" title="Aumentar fonte">A+</button>
          <button
            onClick={alternarContraste}
            aria-pressed={contraste}
            aria-label="Alternar alto contraste"
            title="Alto contraste"
          >
            ◑
          </button>
        </div>
      </div>
    </header>
  )
}
