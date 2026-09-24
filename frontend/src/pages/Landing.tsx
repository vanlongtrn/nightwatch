import { Link } from 'react-router-dom'

export default function Landing() {
  return (
    <div style={{ maxWidth: 620, margin: '96px auto 0', textAlign: 'center' }}>
      <div style={{ fontSize: 44, marginBottom: 8 }}>🌙</div>
      <h1 style={{ fontSize: 40, lineHeight: 1.1, marginBottom: 16, letterSpacing: '-0.02em' }}>
        Watch together.
      </h1>
      <p className="muted" style={{ fontSize: 16, marginBottom: 32 }}>
        Filmabende mit Freunden organisieren und synchron schauen — Film läuft bei allen im selben Takt, mit Chat nebenbei.
      </p>
      <div className="row" style={{ justifyContent: 'center' }}>
        <Link to="/login"><button className="primary" style={{ padding: '10px 22px' }}>Einloggen</button></Link>
        <Link to="/register"><button style={{ padding: '10px 22px' }}>Registrieren</button></Link>
      </div>
    </div>
  )
}
