import { createContext, useContext, useState } from 'react';
import { setToken, getToken } from './api';

// React Context that holds the logged-in user + token across the whole app.
const AuthCtx = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = sessionStorage.getItem('hh_user');
    return raw ? JSON.parse(raw) : null;
  });
  const [token, setTok] = useState(() => getToken());

  function loginWith(authResponse) {
    setToken(authResponse.token);
    setTok(authResponse.token);
    const u = { email: authResponse.email, fullName: authResponse.fullName, role: authResponse.role };
    sessionStorage.setItem('hh_user', JSON.stringify(u));
    setUser(u);
  }

  function logout() {
    setToken('');
    setTok('');
    sessionStorage.removeItem('hh_user');
    setUser(null);
  }

  return (
    <AuthCtx.Provider value={{ user, token, loginWith, logout }}>
      {children}
    </AuthCtx.Provider>
  );
}

export function useAuth() { return useContext(AuthCtx); }
