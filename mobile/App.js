import { Text, Platform } from 'react-native'
import { StatusBar } from 'expo-status-bar'
import { NavigationContainer } from '@react-navigation/native'
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs'
import { SafeAreaProvider, useSafeAreaInsets } from 'react-native-safe-area-context'

import HomeScreen from './src/screens/HomeScreen'
import HumorScreen from './src/screens/HumorScreen'
import FamiliaScreen from './src/screens/FamiliaScreen'
import { cores } from './src/theme'

const Tab = createBottomTabNavigator()

// Ícone de aba em emoji (evita dependência extra de ícones e fica bem grande).
function icone(simbolo) {
  return ({ focused }) => (
    <Text style={{ fontSize: focused ? 26 : 22, lineHeight: 30 }}>{simbolo}</Text>
  )
}

function Abas() {
  // A barra inferior precisa respeitar a área segura do aparelho (barra de
  // gestos / notch). Sem isso o rodapé era cortado em celulares modernos.
  const insets = useSafeAreaInsets()
  const alturaBase = 64
  const folgaInferior = Math.max(insets.bottom, 8)

  return (
    <Tab.Navigator
      screenOptions={{
        headerStyle: { backgroundColor: cores.verde },
        headerTintColor: '#ffffff',
        headerTitleStyle: { fontWeight: '800', fontSize: 22 },
        tabBarActiveTintColor: cores.verde,
        tabBarInactiveTintColor: cores.textoSuave,
        // Esconde o rodapé quando o teclado abre (campo de atividade).
        tabBarHideOnKeyboard: Platform.OS === 'android',
        tabBarLabelStyle: {
          fontSize: 13,
          fontWeight: '700',
          includeFontPadding: false,
          marginBottom: 0,
        },
        tabBarIconStyle: { marginTop: 2 },
        tabBarItemStyle: { paddingTop: 6, paddingBottom: 4 },
        tabBarStyle: {
          height: alturaBase + folgaInferior,
          paddingBottom: folgaInferior,
          paddingTop: 4,
          backgroundColor: cores.cartao,
          borderTopWidth: 1,
          borderTopColor: cores.borda,
        },
      }}
    >
      <Tab.Screen
        name="Inicio"
        component={HomeScreen}
        options={{ title: 'Sénior Afeto', tabBarLabel: 'Início', tabBarIcon: icone('🏠') }}
      />
      <Tab.Screen
        name="Humor"
        component={HumorScreen}
        options={{ title: 'Como estou', tabBarLabel: 'Como estou', tabBarIcon: icone('💬') }}
      />
      <Tab.Screen
        name="Familia"
        component={FamiliaScreen}
        options={{ title: 'Família', tabBarLabel: 'Família', tabBarIcon: icone('💚') }}
      />
    </Tab.Navigator>
  )
}

export default function App() {
  return (
    <SafeAreaProvider>
      <NavigationContainer>
        <StatusBar style="light" />
        <Abas />
      </NavigationContainer>
    </SafeAreaProvider>
  )
}
