import { Pressable, Text, StyleSheet } from 'react-native'
import { cores, fontes, espaco } from '../theme'

// Botão grande e acessível (área de toque ampla, rótulo para leitor de tela).
export default function BotaoGrande({ titulo, onPress, variante = 'primario', desabilitado, acessivelLabel }) {
  const estiloVariante = variante === 'secundario' ? styles.secundario : styles.primario
  const estiloTexto = variante === 'secundario' ? styles.textoSecundario : styles.textoPrimario

  return (
    <Pressable
      onPress={onPress}
      disabled={desabilitado}
      accessibilityRole="button"
      accessibilityLabel={acessivelLabel || titulo}
      style={({ pressed }) => [
        styles.base,
        estiloVariante,
        desabilitado && styles.desabilitado,
        pressed && !desabilitado && styles.pressionado,
      ]}
    >
      <Text style={[styles.texto, estiloTexto]}>{titulo}</Text>
    </Pressable>
  )
}

const styles = StyleSheet.create({
  base: {
    minHeight: 64,
    paddingVertical: espaco.md,
    paddingHorizontal: espaco.lg,
    borderRadius: 16,
    alignItems: 'center',
    justifyContent: 'center',
  },
  primario: { backgroundColor: cores.verde },
  secundario: { backgroundColor: cores.cartao, borderWidth: 2, borderColor: cores.verde },
  pressionado: { opacity: 0.85 },
  desabilitado: { opacity: 0.5 },
  texto: { fontSize: fontes.grande, fontWeight: '800' },
  textoPrimario: { color: '#ffffff' },
  textoSecundario: { color: cores.verdeEscuro },
})
