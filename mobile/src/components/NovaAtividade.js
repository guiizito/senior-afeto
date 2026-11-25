import { useState } from 'react'
import { View, Text, TextInput, StyleSheet, Pressable } from 'react-native'
import BotaoGrande from './BotaoGrande'
import { cores, fontes, espaco } from '../theme'

// Campo de cadastro de uma atividade da rotina (caminhada, visita, consulta…).
// Entrada simples: o que fazer + horário, ambos com letras grandes.
export default function NovaAtividade({ onAdicionar }) {
  const [aberto, setAberto] = useState(false)
  const [titulo, setTitulo] = useState('')
  const [horario, setHorario] = useState('')
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)

  function formatarHorario(valor) {
    const so = (valor || '').replace(/\D/g, '').slice(0, 4)
    if (so.length <= 2) return so
    return `${so.slice(0, 2)}:${so.slice(2)}`
  }

  async function salvar() {
    if (!titulo.trim()) {
      setErro('Escreva o nome da atividade.')
      return
    }
    if (horario && !/^([01]\d|2[0-3]):[0-5]\d$/.test(horario)) {
      setErro('Horário inválido. Use o formato 14:30.')
      return
    }
    setErro('')
    setSalvando(true)
    await onAdicionar({ titulo: titulo.trim(), horario: horario.trim() })
    setSalvando(false)
    setTitulo('')
    setHorario('')
    setAberto(false)
  }

  if (!aberto) {
    return (
      <BotaoGrande
        titulo="➕ Adicionar atividade"
        variante="secundario"
        onPress={() => setAberto(true)}
        acessivelLabel="Adicionar uma nova atividade à sua rotina"
      />
    )
  }

  return (
    <View style={styles.caixa}>
      <Text style={styles.rotulo}>O que você vai fazer?</Text>
      <TextInput
        style={styles.campo}
        value={titulo}
        onChangeText={(t) => { setTitulo(t); setErro('') }}
        placeholder="Ex.: Caminhada na praça"
        placeholderTextColor={cores.textoSuave}
        accessibilityLabel="Nome da atividade"
        autoFocus
        returnKeyType="next"
        maxLength={60}
      />

      <Text style={styles.rotulo}>A que horas? (opcional)</Text>
      <TextInput
        style={[styles.campo, styles.campoHorario]}
        value={horario}
        onChangeText={(t) => { setHorario(formatarHorario(t)); setErro('') }}
        placeholder="14:30"
        placeholderTextColor={cores.textoSuave}
        accessibilityLabel="Horário da atividade"
        keyboardType="number-pad"
        maxLength={5}
        returnKeyType="done"
        onSubmitEditing={salvar}
      />

      {erro ? <Text style={styles.erro}>{erro}</Text> : null}

      <BotaoGrande
        titulo={salvando ? 'Salvando…' : 'Salvar atividade'}
        onPress={salvar}
        desabilitado={salvando}
        acessivelLabel="Salvar a nova atividade"
      />
      <Pressable
        onPress={() => { setAberto(false); setErro(''); }}
        accessibilityRole="button"
        accessibilityLabel="Cancelar"
        style={styles.cancelar}
      >
        <Text style={styles.cancelarTexto}>Cancelar</Text>
      </Pressable>
    </View>
  )
}

const styles = StyleSheet.create({
  caixa: {
    backgroundColor: cores.cartao,
    borderRadius: 18,
    borderWidth: 2,
    borderColor: cores.verde,
    padding: espaco.lg,
  },
  rotulo: {
    fontSize: fontes.corpo,
    fontWeight: '700',
    color: cores.verdeEscuro,
    marginBottom: espaco.xs,
  },
  campo: {
    borderWidth: 2,
    borderColor: cores.borda,
    borderRadius: 14,
    paddingHorizontal: espaco.md,
    paddingVertical: espaco.sm,
    minHeight: 60,
    fontSize: fontes.grande,
    color: cores.texto,
    backgroundColor: cores.creme,
    marginBottom: espaco.md,
  },
  campoHorario: { maxWidth: 160 },
  erro: {
    fontSize: fontes.corpo,
    color: cores.coral,
    fontWeight: '700',
    marginBottom: espaco.sm,
  },
  cancelar: { alignItems: 'center', paddingVertical: espaco.md },
  cancelarTexto: { fontSize: fontes.corpo, fontWeight: '700', color: cores.textoSuave },
})
