import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './auth/AuthContext'
import Layout from './components/Layout'
import Landing from './pages/Landing'
import Login from './pages/Login'
import Register from './pages/Register'
import Movienights from './pages/Movienights'
import NewMovienight from './pages/NewMovienight'
import MovienightDetail from './pages/MovienightDetail'
import WatchParty from './pages/WatchParty'
import EditMovienight from './pages/EditMovienight'
import Admin from './pages/Admin'
import type { ReactNode } from 'react'

function RequireAuth({ children }: { children: ReactNode }) {
  const { token } = useAuth()
  return token ? <>{children}</> : <Navigate to="/login" replace />
}

function Home() {
  const { token } = useAuth()
  return token ? <Navigate to="/movienights" replace /> : <Landing />
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route element={<Layout />}>
            <Route index element={<Home />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/movienights" element={<RequireAuth><Movienights /></RequireAuth>} />
            <Route path="/movienights/new" element={<RequireAuth><NewMovienight /></RequireAuth>} />
            <Route path="/movienights/:id" element={<RequireAuth><MovienightDetail /></RequireAuth>} />
            <Route path="/watchparty/:id" element={<RequireAuth><WatchParty /></RequireAuth>} />
            <Route path="/movienights/:id/edit" element={<RequireAuth><EditMovienight /></RequireAuth>} />
            <Route path="/admin" element={<RequireAuth><Admin /></RequireAuth>} />
          </Route>
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}
