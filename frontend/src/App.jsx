import { useEffect, useState } from 'react'
import './App.css'
const API = 'http://localhost:8081/api'
export default function App() {
  const [text, setText] = useState('')
  const [question, setQuestion] = useState('')
  const [answer, setAnswer] = useState(null)
  const [memories, setMemories] = useState([])
  const [brief, setBrief] = useState(null)
  const [commitment, setCommitment] = useState('')
  const [listening, setListening] = useState(false)
  function voiceCapture() {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition
    if (!SR) { alert('Voice not supported in this browser. Use Chrome.'); return }
    const rec = new SR()
    rec.lang = 'en-US'; rec.interimResults = false
    rec.onstart = () => setListening(true)
    rec.onend = () => setListening(false)
    rec.onresult = e => setText(e.results[0][0].transcript)
    rec.start()
  }
  async function load() {
    const r = await fetch(API + '/memories'); setMemories(await r.json())
    const b = await fetch(API + '/brief'); setBrief(await b.json())
  }
  async function addCommitment() {
    if (!commitment.trim()) return
    await fetch(API + '/commitments', { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({title:commitment, dueAt:null}) })
    setCommitment(''); load()
  }
  useEffect(() => { load() }, [])
  async function save() {
    if (!text.trim()) return
    await fetch(API + '/memories', { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({type:'text',content:text,source:'manual'}) })
    setText(''); load()
  }
  async function ask() {
    const r = await fetch(API + '/ask', { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({question}) })
    setAnswer(await r.json())
  }
  return (
    <div className="app">
      <h1>Memory Truth</h1><p className="sub">Your second brain with proof.</p>
      {brief && <section><h2>Morning brief</h2><p>{brief.summary}</p>
        {brief.openCommitments?.map((c,i)=><div key={i} className="memory">• {c.title}</div>)}</section>}
      <section><h2>Add commitment</h2>
        <input value={commitment} onChange={e=>setCommitment(e.target.value)} placeholder="Ali sends notes tomorrow" />
        <button onClick={addCommitment}>Add commitment</button></section>
      <section><h2>Save a memory</h2>
        <textarea value={text} onChange={e=>setText(e.target.value)} placeholder="Ahmed owes me 5000, return Friday..." />
        <button onClick={voiceCapture}>{listening ? 'Listening...' : '🎙 Speak'}</button>{' '}
        <button onClick={save}>Save memory</button></section>
      <section><h2>Ask your memory</h2>
        <input value={question} onChange={e=>setQuestion(e.target.value)} placeholder="Who owes me money?" />
        <button onClick={ask}>Ask</button>
        {answer && <div className="answer"><p>{answer.answer}</p><small>Confidence: {answer.confidence}</small>
          {answer.sources?.map(s=><div key={s.id} className="source">Source: {s.source} · {s.created_at}</div>)}</div>}
      </section>
      <section><h2>Recent memories</h2>
        {memories.map(m=><div key={m.id} className="memory">{m.content}<small>{m.source} · {m.created_at}</small></div>)}
      </section>
    </div>
  )
}
