import { useState } from 'react';
import { setAuthToken } from './services/api';
import { decodeJwt } from './utils/jwt';
import Login from './components/Login';
import Sidebar from './components/Sidebar';
import Dashboard from './components/Dashboard';
import CarList from './components/CarList';
import AddCar from './components/AddCar';
import Owners from './components/Owners';
import Profile from './components/Profile';

function App() {
  const [token, setToken] = useState(null);
  const [claims, setClaims] = useState(null);
  const [refreshTrigger, setRefreshTrigger] = useState(0);
  const [activeTab, setActiveTab] = useState('dashboard');

  const handleLogin = (tok) => {
    setToken(tok);
    setClaims(decodeJwt(tok));
    setAuthToken(tok);
  };

  const handleLogout = () => {
    setToken(null);
    setClaims(null);
    setAuthToken(null);
    setActiveTab('dashboard');
  };

  if (!token) return <Login onLogin={handleLogin} />;

  const username = claims?.sub || '';
  const role = claims?.role || 'USER';
  const isAdmin = role === 'ADMIN';

  return (
    <div className="app-shell">
      <div className="topbar">
        <div className="topbar-left">
          <div className="login-brand-icon" style={{ width: 32, height: 32, fontSize: 15 }}>C</div>
          <strong>CarManager</strong>
        </div>
        <div className="user-pill">
          <div className="user-avatar">{username.slice(0, 2)}</div>
          <span className="user-name">{username} · {role}</span>
          <button className="btn btn-ghost" onClick={handleLogout} style={{ padding: '6px 14px', fontSize: 12 }}>
            Déconnexion
          </button>
        </div>
      </div>

      <div className="layout">
        <Sidebar active={activeTab} onChange={setActiveTab} />

        <div className="main-content">
          <div className="container">
            {activeTab === 'dashboard' && <Dashboard />}

            {activeTab === 'cars' && (
              <>
                <h1 className="page-title">Gestion de véhicules</h1>
                <p className="page-subtitle">Bienvenue, {username}. Gérez votre flotte de véhicules ci-dessous.</p>
                {isAdmin && <AddCar onAdded={() => setRefreshTrigger(t => t + 1)} />}
                <CarList refreshTrigger={refreshTrigger} isAdmin={isAdmin} />
              </>
            )}

            {activeTab === 'owners' && <Owners isAdmin={isAdmin} />}

            {activeTab === 'profile' && (
              <Profile username={username} role={role} exp={claims?.exp} />
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;
