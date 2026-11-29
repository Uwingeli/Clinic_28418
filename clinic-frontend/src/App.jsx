import { useState } from 'react'
import './App.css'
import Office from './components/office'

function App() {
  const [count, setCount] = useState(0)

  return (
    <>
      <section id="center">
        <Office />

      <section id="spacer"></section>
      </section>
    </>
  )
}

export default App
