import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import { AuthProvider } from './auth'

// Note: StrictMode is intentionally omitted so the WebSocket connects exactly once in dev
// (StrictMode double-invokes effects, which would open two notification connections).
createRoot(document.getElementById('root')).render(
  <AuthProvider>
    <App />
  </AuthProvider>
)
