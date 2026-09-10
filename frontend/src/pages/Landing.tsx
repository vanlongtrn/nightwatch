import { Link } from 'react-router-dom'

export default function Landing() {
  return (
    <div style={{ textAlign: 'center', marginTop: 80 }}>
      <h1 style={{ fontSize: 32, marginBottom: 16 }}>Watch together.</h1>
      <p className="muted" style={{ marginBottom: 32 }}>
        Filmabende mit Freunden organisieren und synchron schauen.
      </p>
      <div className="row" style={{ justifyContent: 'center' }}>
        <Link to="/login"><button className="primary">Einloggen</button></Link>
        <Link to="/register"><button>Registrieren</button></Link>
      </div>
    </div>
  )
}
