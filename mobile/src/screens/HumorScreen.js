import { useState } from 'react'
import { View, Text, TextInput, ScrollView, Pressable, StyleSheet } from 'react-native'
import BotaoGrande from '../components/BotaoGrande'
import { enviarCheckin } from '../services/api'
import { cores, fontes, espaco } from '../theme'

// Check-in de humor com ícones grandes + relato opcional; retorna a resposta acolhedora da IA.
const HUMORES = [
  { valor: 1, emoji: '😢', rotulo: 'Muito triste' },
  { valor: 2, emoji: '😔', rotulo: 'Triste' },
  { valor: 3, emoji: '🙂', rotulo: 'Mais ou menos' },
  { valor: 4, emoji: '😊', rotulo: 'Bem' },
  { valor: 5, emoji: '😄', rotulo: 'Muito bem' },
]

export default function HumorScreen() {
  const [indice, setIndice] = useState(null)
  const [relato, setRelato] = useState('')
  const [resposta, setResposta] = useState(null)
  const [enviando, setEnviando] = useState(false)

  async function enviar() {
    if (!indice || enviando) return
    setEnviando(true)
    setResposta(null)
    const origem = relato.trim() ? 'TEXTO' : 'ICONE'
    const r = await enviarCheckin({ indiceHumor: indice, origem, relato: relato.trim() })
    setResposta(r.respostaAssistente)
    setEnviando(false)
  }

  return (
    <ScrollView style={styles.tela} contentContainerStyle={styles.conteudo}>
      <Text style={styles.titulo}>Como você está hoje?</Text>
      <Text style={styles.sub}>Toque em uma carinha</Text>

      <View style={styles.humores}>
        {HUMORES.map((h) => (
          <Pressable
            key={h.valor}
            onPress={() => setIndice(h.valor)}
            accessibilityRole="button"
            accessibilityLabel={h.rotulo}
            accessibilityState={{ selected: indice === h.valor }}
            style={[styles.humor, indice === h.valor && styles.humorAtivo]}
          >
            <Text style={styles.emoji}>{h.emoji}</Text>
          </Pressable>
        ))}
      </View>

      <Text style={styles.label}>Quer desabafar um pouquinho? (opcional)</Text>
      <TextInput
        style={styles.input}
        placeholder="Conte como foi o seu dia…"
        placeholderTextColor={cores.textoSuave}
        value={relato}
        onChangeText={setRelato}
        multiline
        accessibilityLabel="Campo para contar como foi o seu dia"
      />

      <BotaoGrande
        titulo={enviando ? 'Enviando…' : 'Enviar'}
        onPress={enviar}
        desabilitado={!indice || enviando}
      />

      {resposta && (
        <View style={styles.respostaCard}>
          <Text style={styles.respostaTitulo}>Seu assistente diz:</Text>
          <Text style={styles.respostaTexto}>{resposta}</Text>
        </View>
      )}
    </ScrollView>
  )
}

const styles = StyleSheet.create({
  tela: { flex: 1, backgroundColor: cores.creme },
  conteudo: { padding: espaco.lg, paddingBottom: espaco.xl },
  titulo: { fontSize: fontes.titulo, fontWeight: '800', color: cores.verdeEscuro },
  sub: { fontSize: fontes.corpo, color: cores.textoSuave, marginBottom: espaco.lg },
  humores: { flexDirection: 'row', justifyContent: 'space-between', marginBottom: espaco.lg },
  humor: {
    width: 60, height: 60, borderRadius: 30, alignItems: 'center', justifyContent: 'center',
    backgroundColor: cores.cartao, borderWidth: 2, borderColor: cores.borda,
  },
  humorAtivo: { borderColor: cores.verde, backgroundColor: cores.verdeClaro, transform: [{ scale: 1.1 }] },
  emoji: { fontSize: 30 },
  label: { fontSize: fontes.corpo, color: cores.texto, marginBottom: espaco.sm, fontWeight: '600' },
  input: {
    backgroundColor: cores.cartao, borderWidth: 1, borderColor: cores.borda, borderRadius: 14,
    padding: espaco.md, fontSize: fontes.corpo, color: cores.texto, minHeight: 100,
    textAlignVertical: 'top', marginBottom: espaco.lg,
  },
  respostaCard: {
    marginTop: espaco.lg, backgroundColor: cores.verdeClaro, borderRadius: 16, padding: espaco.lg,
  },
  respostaTitulo: { fontSize: fontes.pequeno, fontWeight: '700', color: cores.verdeEscuro, marginBottom: espaco.xs },
  respostaTexto: { fontSize: fontes.grande, color: '#0b3d39', lineHeight: 30 },
})
