import { useState, useEffect, useCallback } from 'react'
import {
  View,
  Text,
  ScrollView,
  StyleSheet,
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
} from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import BotaoGrande from '../components/BotaoGrande'
import NovaAtividade from '../components/NovaAtividade'
import {
  buscarDosesDeHoje,
  confirmarDose,
  buscarAtividades,
  adicionarAtividade,
  concluirAtividade,
} from '../services/api'
import { cores, fontes, espaco } from '../theme'

// Tela inicial do idoso: lembretes de medicação do dia, com confirmação em 1
// toque, e a rotina de atividades (com cadastro de novas atividades).
export default function HomeScreen() {
  const insets = useSafeAreaInsets()
  const [doses, setDoses] = useState(null)
  const [atividades, setAtividades] = useState(null)
  const [confirmando, setConfirmando] = useState(null)

  const carregar = useCallback(async () => {
    const [d, a] = await Promise.all([buscarDosesDeHoje(), buscarAtividades()])
    setDoses(d)
    setAtividades(a)
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  async function confirmar(registroId) {
    setConfirmando(registroId)
    await confirmarDose(registroId)
    await carregar()
    setConfirmando(null)
  }

  async function concluir(id) {
    setConfirmando(id)
    await concluirAtividade(id)
    await carregar()
    setConfirmando(null)
  }

  async function criarAtividade(dados) {
    await adicionarAtividade(dados)
    await carregar()
  }

  const pendentes = (doses || []).filter((d) => d.status !== 'CONFIRMADO').length

  return (
    <KeyboardAvoidingView
      style={styles.tela}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      keyboardVerticalOffset={Platform.OS === 'ios' ? 90 : 0}
    >
      <ScrollView
        style={styles.tela}
        contentContainerStyle={[
          styles.conteudo,
          // Garante que o último cartão não fique escondido atrás do rodapé.
          { paddingBottom: espaco.xl + insets.bottom },
        ]}
        keyboardShouldPersistTaps="handled"
      >
        <Text style={styles.saudacao}>Olá, Dona Neide! 💛</Text>
        <Text style={styles.resumo}>
          {pendentes === 0
            ? 'Tudo em dia por aqui. Que orgulho de você!'
            : `Você tem ${pendentes} remédio(s) para hoje.`}
        </Text>

        {doses === null ? (
          <ActivityIndicator size="large" color={cores.verde} style={{ marginTop: espaco.xl }} />
        ) : (
          doses.map((d) => {
            const confirmado = d.status === 'CONFIRMADO'
            return (
              <View key={d.registroId} style={[styles.card, confirmado && styles.cardFeito]}>
                <View style={styles.cardTopo}>
                  <Text style={styles.horario}>{d.horario || ''}</Text>
                  {confirmado && <Text style={styles.selo}>✔️ Tomado</Text>}
                </View>
                <Text style={styles.medicamento}>
                  {d.medicamento} {d.dosagem ? `· ${d.dosagem}` : ''}
                </Text>
                {!confirmado && (
                  <BotaoGrande
                    titulo={confirmando === d.registroId ? 'Confirmando…' : 'Já tomei! ✔️'}
                    onPress={() => confirmar(d.registroId)}
                    desabilitado={confirmando === d.registroId}
                    acessivelLabel={`Confirmar que tomou ${d.medicamento}`}
                  />
                )}
              </View>
            )
          })
        )}

        <Text style={styles.secao}>Minhas atividades</Text>

        {atividades === null ? (
          <ActivityIndicator size="large" color={cores.verde} style={{ marginTop: espaco.md }} />
        ) : (
          <>
            {atividades.length === 0 && (
              <Text style={styles.vazio}>
                Você ainda não cadastrou nenhuma atividade para hoje.
              </Text>
            )}
            {atividades.map((a) => {
              const feita = a.status === 'CONCLUIDA'
              return (
                <View key={a.id} style={[styles.card, feita && styles.cardFeito]}>
                  <View style={styles.cardTopo}>
                    <Text style={styles.horario}>{a.horario || 'Qualquer hora'}</Text>
                    {feita && <Text style={styles.selo}>✔️ Feita</Text>}
                  </View>
                  <Text style={styles.medicamento}>{a.titulo}</Text>
                  {!feita && (
                    <BotaoGrande
                      titulo={confirmando === a.id ? 'Registrando…' : 'Já fiz! ✔️'}
                      onPress={() => concluir(a.id)}
                      desabilitado={confirmando === a.id}
                      acessivelLabel={`Marcar a atividade ${a.titulo} como feita`}
                    />
                  )}
                </View>
              )
            })}
            <NovaAtividade onAdicionar={criarAtividade} />
          </>
        )}
      </ScrollView>
    </KeyboardAvoidingView>
  )
}

const styles = StyleSheet.create({
  tela: { flex: 1, backgroundColor: cores.creme },
  conteudo: { padding: espaco.lg },
  saudacao: { fontSize: fontes.titulo, fontWeight: '800', color: cores.verdeEscuro },
  resumo: { fontSize: fontes.corpo, color: cores.textoSuave, marginTop: espaco.xs, marginBottom: espaco.lg },
  secao: {
    fontSize: fontes.subtitulo,
    fontWeight: '800',
    color: cores.verdeEscuro,
    marginTop: espaco.lg,
    marginBottom: espaco.md,
  },
  vazio: {
    fontSize: fontes.corpo,
    color: cores.textoSuave,
    marginBottom: espaco.md,
  },
  card: {
    backgroundColor: cores.cartao,
    borderRadius: 18,
    borderWidth: 1,
    borderColor: cores.borda,
    padding: espaco.lg,
    marginBottom: espaco.md,
  },
  cardFeito: { borderColor: cores.sucesso, backgroundColor: '#f0fdf4' },
  cardTopo: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  horario: { fontSize: fontes.subtitulo, fontWeight: '800', color: cores.verde },
  selo: { fontSize: fontes.corpo, fontWeight: '700', color: cores.sucesso },
  medicamento: { fontSize: fontes.grande, color: cores.texto, marginVertical: espaco.sm },
})
