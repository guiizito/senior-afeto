import { useState, useRef, useEffect } from 'react'
import { gerarResposta } from '../services/assistente.js'

// Seção 3 — Módulo Demonstrativo da IA Empática.
// Simula, em tempo real, o assistente acolhedor do Sénior Afeto.
const SUGESTOES = [
  'Hoje acordei com saudade de caminhar na praça.',
  'Estou me sentindo um pouco sozinha.',
  'Dormi bem e acordei feliz!',
  'Estou com uma dorzinha no corpo.',
]

export default function DemoIA() {
  const [mensagens, setMensagens] = useState([
    { autor: 'ia', texto: 'Olá! Sou o assistente do Sénior Afeto. Como você está se sentindo hoje? 💛' },
  ])
  const [texto, setTexto] = useState('')
  const [carregando, setCarregando] = useState(false)
  const fimRef = useRef(null)

  useEffect(() => {
    fimRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [mensagens, carregando])

  async function enviar(conteudo) {
    const msg = (conteudo ?? texto).trim()
    if (!msg || carregando) return
    setTexto('')
    setMensagens((m) => [...m, { autor: 'idoso', texto: msg }])
    setCarregando(true)
    try {
      const resposta = await gerarResposta(msg)
      setMensagens((m) => [...m, { autor: 'ia', texto: resposta }])
    } finally {
      setCarregando(false)
    }
  }

  function aoEnviarFormulario(e) {
    e.preventDefault()
    enviar()
  }

  return (
    <section id="assistente" className="secao secao-demo">
      <div className="container">
        <h2>Converse com o assistente acolhedor</h2>
        <p className="secao-intro">
          Experimente uma conversa como a que o idoso teria no app. Em produção, as respostas vêm
          da IA do Google Gemini através do nosso back-end, com um prompt especializado em
          acolhimento gerontológico.
        </p>

        <div className="chat" role="log" aria-live="polite" aria-label="Conversa com o assistente">
          <div className="chat-mensagens">
            {mensagens.map((m, i) => (
              <div key={i} className={`balao balao-${m.autor}`}>
                {m.texto}
              </div>
            ))}
            {carregando && (
              <div className="balao balao-ia balao-digitando" aria-label="Assistente digitando">
                <span></span><span></span><span></span>
              </div>
            )}
            <div ref={fimRef} />
          </div>

          <div className="chat-sugestoes">
            {SUGESTOES.map((s) => (
              <button key={s} className="chip" onClick={() => enviar(s)} disabled={carregando}>
                {s}
              </button>
            ))}
          </div>

          <form className="chat-entrada" onSubmit={aoEnviarFormulario}>
            <label htmlFor="campo-mensagem" className="sr-only">Sua mensagem</label>
            <input
              id="campo-mensagem"
              type="text"
              placeholder="Conte como você está se sentindo…"
              value={texto}
              onChange={(e) => setTexto(e.target.value)}
              autoComplete="off"
            />
            <button type="submit" className="botao botao-primario" disabled={carregando || !texto.trim()}>
              Enviar
            </button>
          </form>
        </div>

        <p className="demo-aviso">
          ⚠️ Demonstração educativa. O assistente não fornece diagnósticos nem prescrições; em
          situações de urgência, orienta procurar um familiar ou o serviço de emergência (192).
        </p>
      </div>
    </section>
  )
}
