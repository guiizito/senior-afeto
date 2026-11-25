/**
 * Teste de integração: o app contra o back-end real.
 *
 * Não reescreve as chamadas — importa o PRÓPRIO src/services/api.js que a tela
 * usa. É isso que torna o teste útil: se alguém mudar um nome de campo no
 * back-end, ou o serviço do app deixar de casar com a API, aqui quebra.
 *
 * Uso:
 *   node tests/integracao-api.mjs
 *   API_URL=http://192.168.0.10:8080 node tests/integracao-api.mjs
 *
 * Precisa do banco e do back-end no ar (ver docs COMO_TESTAR.md).
 */
import { readFile } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'
import path from 'node:path'

const API_URL = process.env.API_URL || 'http://localhost:8080'
const IDOSO = process.env.IDOSO_ID || '00000000-0000-0000-0000-000000000001'

process.env.EXPO_PUBLIC_API_URL = API_URL

// ---------------------------------------------------------------------------
// Carrega o serviço do app.
//
// src/services/api.js usa sintaxe de módulo (import/export), mas o projeto não
// é "type": "module" — mudar isso quebraria o babel.config.js do Expo. Então
// lemos o arquivo e o importamos como módulo em memória. O serviço não tem
// imports relativos, por isso funciona sem nenhuma adaptação.
// ---------------------------------------------------------------------------
const aqui = path.dirname(fileURLToPath(import.meta.url))
const caminhoApi = path.join(aqui, '..', 'src', 'services', 'api.js')
const fonte = await readFile(caminhoApi, 'utf8')
const api = await import(
  'data:text/javascript;base64,' + Buffer.from(fonte, 'utf8').toString('base64')
)

// ---------------------------------------------------------------------------
// Infra mínima de teste (sem dependências — roda com o Node puro)
// ---------------------------------------------------------------------------
let passou = 0
let falhou = 0

function conferir(descricao, condicao, detalhe = '') {
  if (condicao) {
    passou++
    console.log(`  ok   ${descricao}`)
  } else {
    falhou++
    console.log(`  FALHOU  ${descricao}${detalhe ? ` — ${detalhe}` : ''}`)
  }
}

function secao(titulo) {
  console.log(`\n${titulo}`)
}

// ---------------------------------------------------------------------------
// O teste
// ---------------------------------------------------------------------------
console.log(`Back-end: ${API_URL}`)
console.log(`Idoso:    ${IDOSO}`)

// Garante que o back-end está mesmo no ar. Sem isso, o api.js cairia no modo
// offline e o teste passaria sem ter testado nada.
secao('Conexão')
let online = false
try {
  const r = await fetch(`${API_URL}/api/idosos/${IDOSO}/atividades`)
  online = r.ok
  conferir('back-end responde', r.ok, `HTTP ${r.status}`)
} catch (e) {
  conferir('back-end responde', false, e.message)
}
if (!online) {
  console.log(
    '\nO back-end não respondeu. Suba o banco e a aplicação antes (COMO_TESTAR.md)\n' +
    'e, se estiver testando pelo celular/outra máquina, passe API_URL com o IP da rede.'
  )
  process.exit(1)
}

secao('Atividades — ciclo completo')
const antes = await api.buscarAtividades()
conferir('a agenda do dia vem como lista', Array.isArray(antes))

const nova = await api.adicionarAtividade({ titulo: 'Missa das 19h', horario: '19:00' })
conferir('cadastrar devolve um id', Boolean(nova && nova.id))
conferir('o título volta igual', nova.titulo === 'Missa das 19h', JSON.stringify(nova.titulo))
conferir('o horário volta como HH:mm', nova.horario === '19:00', JSON.stringify(nova.horario))
conferir('nasce PENDENTE', nova.status === 'PENDENTE', JSON.stringify(nova.status))

// Se o back-end estiver fora, o api.js cria um id local curto ("a3"); um id de
// verdade é UUID. Isso denuncia um falso positivo em modo offline.
conferir(
  'o id é um UUID (ou seja: veio do banco, não do modo offline)',
  /^[0-9a-f]{8}-[0-9a-f]{4}-/i.test(String(nova.id)),
  String(nova.id)
)

const feita = await api.concluirAtividade(nova.id)
conferir('concluir devolve CONCLUIDA', feita.status === 'CONCLUIDA', JSON.stringify(feita.status))

const depois = await api.buscarAtividades()
const relida = depois.find((a) => a.id === nova.id)
conferir('a atividade aparece na agenda', Boolean(relida))
conferir('e persistiu como CONCLUIDA', relida && relida.status === 'CONCLUIDA')

await api.removerAtividade(nova.id)
const final = await api.buscarAtividades()
conferir('depois de remover, sai da agenda', !final.some((a) => a.id === nova.id))

secao('Doses — campos que a tela exibe')
const doses = await api.buscarDosesDeHoje()
conferir('a lista de doses vem preenchida', Array.isArray(doses) && doses.length > 0)
for (const d of doses) {
  const rotulo = d.medicamento || '(sem nome)'
  conferir(`dose "${rotulo}" tem nome do medicamento`, Boolean(d.medicamento))
  conferir(`dose "${rotulo}" tem horário`, Boolean(d.horario))
  conferir(`dose "${rotulo}" tem id de registro`, Boolean(d.registroId))
}

// ---------------------------------------------------------------------------
console.log(`\n${passou} verificações ok, ${falhou} falhas.`)
process.exit(falhou === 0 ? 0 : 1)
