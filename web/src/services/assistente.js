// Serviço do "Assistente Afetuoso" demonstrado na landing page.
//
// Em produção, a resposta vem do back-end Spring Boot, que chama a API do
// Google Gemini com o System Prompt gerontológico. Para o módulo demonstrativo
// (público, sem login de idoso), usamos uma simulação local empática, com o
// mesmo tom do assistente. Se a variável VITE_API_URL estiver configurada e
// houver um endpoint de demonstração, a chamada real é tentada primeiro.

const API_URL = import.meta.env.VITE_API_URL

// Respostas acolhedoras base (tom do System Prompt: empático, curto, motivador).
const RESPOSTAS = {
  tristeza: [
    'Compreendo o seu coração hoje. Dias assim pedem mais carinho — que tal um pouco de sol na janela?',
    'Sentir saudade é sinal de amor. Respire fundo: você não está sozinho(a), estamos aqui com você.',
  ],
  solidao: [
    'A sua companhia importa muito. Que tal mandar um áudio para alguém querido agora mesmo?',
    'Você é especial e lembrado. Um café quentinho e uma música boa podem aquecer esse momento.',
  ],
  dor: [
    'Sinto muito que esteja desconfortável. Se a dor for forte, avise um familiar ou ligue 192, combinado?',
    'Cuide-se com gentileza hoje. Caso a dor aumente, procure um familiar ou o serviço de emergência.',
  ],
  alegria: [
    'Que alegria ler isso! Guarde esse sorriso e, se puder, compartilhe com quem você ama.',
    'Fico muito feliz com você! Dias bons merecem ser celebrados com um bom descanso também.',
  ],
  padrao: [
    'Estou aqui com você. Lembre-se de tomar seu remedinho no horário e beber bastante água hoje.',
    'Obrigado por compartilhar. Vá com calma, um passo de cada vez — você está indo muito bem.',
  ],
}

function escolher(lista) {
  return lista[Math.floor(Math.random() * lista.length)]
}

function respostaLocal(texto) {
  const t = (texto || '').toLowerCase()
  if (/(trist|saudade|chate|desanim|sozinho triste)/.test(t)) return escolher(RESPOSTAS.tristeza)
  if (/(sozinh|solid|ningu[ée]m)/.test(t)) return escolher(RESPOSTAS.solidao)
  if (/(dor|doendo|mal[- ]estar|tontura|cansad)/.test(t)) return escolher(RESPOSTAS.dor)
  if (/(feliz|alegr|bem|ótimo|otimo|content)/.test(t)) return escolher(RESPOSTAS.alegria)
  return escolher(RESPOSTAS.padrao)
}

export async function gerarResposta(texto) {
  // Tenta o back-end real, se configurado.
  if (API_URL) {
    try {
      const resp = await fetch(`${API_URL}/api/demo/assistente`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ relato: texto }),
      })
      if (resp.ok) {
        const dados = await resp.json()
        if (dados && dados.respostaAssistente) return dados.respostaAssistente
      }
    } catch {
      // Silencioso: cai para a simulação local.
    }
  }
  // Simulação local (pequeno atraso para parecer "pensando").
  await new Promise((r) => setTimeout(r, 600))
  return respostaLocal(texto)
}
