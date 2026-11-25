import Header from './components/Header.jsx'
import Hero from './components/Hero.jsx'
import SilverEconomy from './components/SilverEconomy.jsx'
import DemoIA from './components/DemoIA.jsx'
import Governanca from './components/Governanca.jsx'
import Equipe from './components/Equipe.jsx'
import Footer from './components/Footer.jsx'

export default function App() {
  return (
    <>
      <a href="#inicio" className="pular-conteudo">Pular para o conteúdo</a>
      <Header />
      <main>
        <Hero />
        <SilverEconomy />
        <DemoIA />
        <Governanca />
        <Equipe />
      </main>
      <Footer />
    </>
  )
}
