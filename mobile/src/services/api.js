// Serviço de dados do app do idoso.
//
// Se EXPO_PUBLIC_API_URL estiver definida, usa o back-end Spring Boot real.
// Caso contrário (demonstração no evento, sem servidor), usa dados e respostas
// locais — garantindo que o app funcione offline na apresentação.

const API_URL = process.env.EXPO_PUBLIC_API_URL
// UUID de exemplo do idoso (Dona Neide) — alinhado ao seed do banco em produção.
const IDOSO_DEMO = '00000000-0000-0000-0000-000000000001'

// ---------- Dados locais de demonstração ----------
let dosesLocais = [
  { registroId: 'd1', medicamento: 'Losartana', dosagem: '50 mg', horario: '09:00', status: 'PENDENTE' },
  { registroId: 'd2', medicamento: 'Metformina', dosagem: '850 mg', horario: '20:00', status: 'PENDENTE' },
]

const recompensasLocais = [
  { id: 'r1', tipo: 'FOTO', mensagem: 'Foto do seu neto na praça pra alegrar o dia! 💚', autor: 'Roberto (filho)' },
  { id: 'r2', tipo: 'AUDIO', mensagem: 'Áudio: "Bom dia, mãe! Já tomou o cafezinho?"', autor: 'Roberto (filho)' },
]

const RESPOSTAS = {
  tristeza: 'Compreendo o seu coração hoje. Dias assim pedem carinho — que tal um pouco de sol na janela? 💛',
  solidao: 'A sua companhia importa muito. Que tal mandar um áudio para alguém querido agora mesmo?',
  dor: 'Sinto muito que esteja desconfortável. Se a dor for forte, avise um familiar ou ligue 192, combinado?',
  alegria: 'Que alegria ler isso! Guarde esse sorriso e, se puder, compartilhe com quem você ama. 😊',
  padrao: 'Estou aqui com você. Lembre-se de beber água e tomar seu remedinho no horário. Você está indo bem!',
}

function respostaLocal(texto, indice) {
  const t = (texto || '').toLowerCase()
  if (/(trist|saudade|chate|desanim)/.test(t)) return RESPOSTAS.tristeza
  if (/(sozinh|solid|ningu)/.test(t)) return RESPOSTAS.solidao
  if (/(dor|doendo|mal|tontura|cansad)/.test(t)) return RESPOSTAS.dor
  if (/(feliz|alegr|bem|ótimo|otimo|content)/.test(t) || indice >= 4) return RESPOSTAS.alegria
  if (indice <= 2) return RESPOSTAS.tristeza
  return RESPOSTAS.padrao
}

// ---------- API pública ----------

export async function buscarDosesDeHoje() {
  if (API_URL) {
    try {
      const r = await fetch(`${API_URL}/api/idosos/${IDOSO_DEMO}/doses-hoje`)
      if (r.ok) return await r.json()
    } catch {}
  }
  return Promise.resolve(dosesLocais.map((d) => ({ ...d })))
}

export async function confirmarDose(registroId) {
  if (API_URL) {
    try {
      const r = await fetch(`${API_URL}/api/adesoes/${registroId}/confirmar`, { method: 'PATCH' })
      if (r.ok) return await r.json()
    } catch {}
  }
  dosesLocais = dosesLocais.map((d) =>
    d.registroId === registroId ? { ...d, status: 'CONFIRMADO' } : d
  )
  return Promise.resolve({ registroId, status: 'CONFIRMADO' })
}

export async function enviarCheckin({ indiceHumor, origem, relato }) {
  // Texto enviado à IA: o desabafo do idoso ou, se não houver, um resumo do humor.
  const texto = relato && relato.trim()
    ? relato.trim()
    : `Hoje estou me sentindo ${indiceHumor} de 5.`

  if (API_URL) {
    try {
      // Endpoint público de IA (não exige idoso cadastrado) — chama o Gemini de verdade.
      const r = await fetch(`${API_URL}/api/demo/assistente`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ relato: texto }),
      })
      if (r.ok) {
        const dados = await r.json()
        if (dados && dados.respostaAssistente) return { respostaAssistente: dados.respostaAssistente }
      }
    } catch {}
  }
  await new Promise((res) => setTimeout(res, 600))
  return { respostaAssistente: respostaLocal(relato, indiceHumor) }
}

export async function buscarRecompensas() {
  // Mantido local; em produção: GET /api/idosos/{id}/recompensas
  return Promise.resolve(recompensasLocais)
}

// ---------- Atividades do dia (rotina do idoso) ----------
//
// Em produção: GET/POST /api/idosos/{id}/atividades e
// PATCH /api/atividades/{id}/concluir. Sem back-end, a lista vive em memória
// para a demonstração.

let atividadesLocais = [
  { id: 'a1', titulo: 'Caminhada na praça', horario: '07:30', status: 'PENDENTE' },
  { id: 'a2', titulo: 'Ligar para o Roberto', horario: '18:00', status: 'PENDENTE' },
]

let proximaAtividade = 3

export async function buscarAtividades() {
  if (API_URL) {
    try {
      const r = await fetch(`${API_URL}/api/idosos/${IDOSO_DEMO}/atividades`)
      if (r.ok) return await r.json()
    } catch {}
  }
  return Promise.resolve(atividadesLocais.map((a) => ({ ...a })))
}

export async function adicionarAtividade({ titulo, horario }) {
  const nova = {
    titulo: (titulo || '').trim(),
    horario: (horario || '').trim(),
  }
  if (API_URL) {
    try {
      const r = await fetch(`${API_URL}/api/idosos/${IDOSO_DEMO}/atividades`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(nova),
      })
      if (r.ok) return await r.json()
    } catch {}
  }
  const registro = { id: `a${proximaAtividade++}`, ...nova, status: 'PENDENTE' }
  atividadesLocais = [...atividadesLocais, registro]
  return Promise.resolve(registro)
}

export async function concluirAtividade(id) {
  if (API_URL) {
    try {
      const r = await fetch(`${API_URL}/api/atividades/${id}/concluir`, { method: 'PATCH' })
      if (r.ok) return await r.json()
    } catch {}
  }
  atividadesLocais = atividadesLocais.map((a) =>
    a.id === id ? { ...a, status: 'CONCLUIDA' } : a
  )
  return Promise.resolve({ id, status: 'CONCLUIDA' })
}

export async function removerAtividade(id) {
  if (API_URL) {
    try {
      const r = await fetch(`${API_URL}/api/atividades/${id}`, { method: 'DELETE' })
      if (r.ok) return { id }
    } catch {}
  }
  atividadesLocais = atividadesLocais.filter((a) => a.id !== id)
  return Promise.resolve({ id })
}
