import { useState, useEffect } from 'react'
import { View, Text, ScrollView, StyleSheet, ActivityIndicator } from 'react-native'
import { buscarRecompensas } from '../services/api'
import { cores, fontes, espaco } from '../theme'

// Recompensas familiares: áudios, fotos e mensagens carinhosas recebidas da família.
const ICONE = { FOTO: '📷', AUDIO: '🎧', TEXTO: '💌' }

export default function FamiliaScreen() {
  const [itens, setItens] = useState(null)

  useEffect(() => {
    buscarRecompensas().then(setItens)
  }, [])

  return (
    <ScrollView style={styles.tela} contentContainerStyle={styles.conteudo}>
      <Text style={styles.titulo}>Carinho da família 💚</Text>
      <Text style={styles.sub}>Mensagens que chegaram para você</Text>

      {itens === null ? (
        <ActivityIndicator size="large" color={cores.verde} style={{ marginTop: espaco.xl }} />
      ) : itens.length === 0 ? (
        <Text style={styles.vazio}>Ainda não há mensagens. Elas aparecerão aqui. 💛</Text>
      ) : (
        itens.map((it) => (
          <View key={it.id} style={styles.card}>
            <Text style={styles.icone}>{ICONE[it.tipo] || '💌'}</Text>
            <View style={styles.cardInfo}>
              <Text style={styles.mensagem}>{it.mensagem}</Text>
              {it.autor && <Text style={styles.autor}>— {it.autor}</Text>}
            </View>
          </View>
        ))
      )}
    </ScrollView>
  )
}

const styles = StyleSheet.create({
  tela: { flex: 1, backgroundColor: cores.creme },
  conteudo: { padding: espaco.lg, paddingBottom: espaco.xl },
  titulo: { fontSize: fontes.titulo, fontWeight: '800', color: cores.verdeEscuro },
  sub: { fontSize: fontes.corpo, color: cores.textoSuave, marginBottom: espaco.lg },
  vazio: { fontSize: fontes.corpo, color: cores.textoSuave, marginTop: espaco.xl, textAlign: 'center' },
  card: {
    flexDirection: 'row', gap: espaco.md, alignItems: 'center',
    backgroundColor: cores.cartao, borderRadius: 18, borderWidth: 1, borderColor: cores.borda,
    borderLeftWidth: 5, borderLeftColor: cores.coral, padding: espaco.lg, marginBottom: espaco.md,
  },
  icone: { fontSize: 36 },
  cardInfo: { flex: 1 },
  mensagem: { fontSize: fontes.corpo, color: cores.texto, lineHeight: 28 },
  autor: { fontSize: fontes.pequeno, color: cores.textoSuave, marginTop: espaco.xs, fontWeight: '600' },
})
