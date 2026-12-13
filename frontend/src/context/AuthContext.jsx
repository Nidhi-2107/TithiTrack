import { createContext, useContext, useEffect, useState } from 'react';
import { authService } from '../services/authService';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('tithitrack_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('tithitrack_token');
    if (!token) {
      setLoading(false);
      return;
    }
    authService.me()
      .then((userData) => {
        setUser(userData);
        localStorage.setItem('tithitrack_user', JSON.stringify(userData));
      })
      .catch(() => {
        localStorage.removeItem('tithitrack_token');
        localStorage.removeItem('tithitrack_user');
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  const loginSuccess = (authResponse) => {
    localStorage.setItem('tithitrack_token', authResponse.token);
    localStorage.setItem('tithitrack_user', JSON.stringify(authResponse.user));
    setUser(authResponse.user);
  };

  const logout = () => {
    localStorage.removeItem('tithitrack_token');
    localStorage.removeItem('tithitrack_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, loginSuccess, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
