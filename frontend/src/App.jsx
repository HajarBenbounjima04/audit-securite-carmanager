import { useState } from 'react';
import { setAuthToken } from './services/api';
import Login from './components/Login';
import CarList from './components/CarList';
import AddCar from './components/AddCar';

function App() {
  const [token, setToken] = useState(null);
  const [username, setUsername] = useState('');
  const [refreshTrigger, setRefreshTrigger] = useState(0);

  const handleLogin = (tok, user) => {
    setToken(tok);
    setUsername(user);
    setAuthToken(tok);
  };

  const handleLogout = () => {
    setToken(null);
    setAuthToken(null);
  };

  if (!token) return <Login onLogin={handleLogin} />;

  return (
    <div className="app-shell">
      <div className="topbar">
        <div className="topbar-left">
          <div className="login-brand-icon" style={{ width: 32, height: 32, fontSize: 15 }}>C</div>
          <strong>CarManager</strong>
        </div>
        <div className="user-pill">
          <div className="user-avatar">{username.slice(0, 2)}</div>
          <span className="user-name">{username}</span>
          <button className="btn btn-ghost" onClick={handleLogout} style={{ padding: '6px 14px', fontSize: 12 }}>
            Déconnexion
          </button>
        </div>
      </div>

      <div className="container">
        <h1 className="page-title">Gestion de véhicules</h1>
        <p className="page-subtitle">Bienvenue, {username}. Gérez votre flotte de véhicules ci-dessous.</p>

        <AddCar onAdded={() => setRefreshTrigger(t => t + 1)} />
        <CarList refreshTrigger={refreshTrigger} />
      </div>
    </div>
  );
}

export default App;
