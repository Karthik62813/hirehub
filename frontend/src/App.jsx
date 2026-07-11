import { useEffect, useState } from 'react';
import { useAuth } from './auth';
import { AuthPage, CandidateView, RecruiterView } from './views';
import { connectNotifications } from './ws';

// Presentational toast list.
function ToastList({ toasts }) {
  return (
    <div className="toaster">
      {toasts.map((t) => (
        <div className="toast" key={t.id}>
          <strong>{t.type === 'NEW_APPLICANT' ? '🔔 New applicant' : '📣 Status update'}</strong>
          <div>{t.message}</div>
        </div>
      ))}
    </div>
  );
}

export default function App() {
  const { user, token, logout } = useAuth();
  const [toasts, setToasts] = useState([]);
  // The most recent realtime notification. It's a NEW object each time, so child views can
  // useEffect on it to update their own lists (e.g. the candidate's "My Applications").
  const [lastMessage, setLastMessage] = useState(null);

  // Single WebSocket connection for the whole app, opened once we have a token.
  useEffect(() => {
    if (!token) return;
    const client = connectNotifications(token, (n) => {
      setLastMessage(n);                                  // -> drives live list updates in the views
      const id = Date.now() + '-' + Math.random().toString(36).slice(2);
      setToasts((t) => [...t, { id, ...n }]);             // -> drives the toast popups
      setTimeout(() => setToasts((t) => t.filter((x) => x.id !== id)), 6000);
    });
    return () => client.deactivate();
  }, [token]);

  if (!user) return <AuthPage />;

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand small">Hire<span>Hub</span></div>
        <div className="user">
          <span className="muted">{user.fullName} · {user.role}</span>
          <button onClick={logout}>Logout</button>
        </div>
      </header>
      <main>
        {user.role === 'RECRUITER'
          ? <RecruiterView lastMessage={lastMessage} />
          : <CandidateView lastMessage={lastMessage} />}
      </main>
      <ToastList toasts={toasts} />
    </div>
  );
}
