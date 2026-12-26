export default function Profile({ username, role, exp }) {
  const expiryDate = exp ? new Date(exp * 1000).toLocaleString('fr-FR') : 'N/A';

  return (
    <div>
      <h1 className="page-title">Mon profil</h1>
      <p className="page-subtitle">Informations de votre session actuelle.</p>

      <div className="card" style={{ maxWidth: 480 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 16, marginBottom: 20 }}>
          <div className="user-avatar" style={{ width: 56, height: 56, fontSize: 20 }}>
            {username?.slice(0, 2)}
          </div>
          <div>
            <div style={{ fontWeight: 700, fontSize: 18 }}>{username}</div>
            <span className="badge">{role}</span>
          </div>
        </div>
        <div style={{ borderTop: '1px solid var(--border)', paddingTop: 16 }}>
          <p style={{ margin: '8px 0', fontSize: 14 }}>
            <strong>Rôle :</strong> {role}
          </p>
          <p style={{ margin: '8px 0', fontSize: 14, color: 'var(--text-muted)' }}>
            <strong>Session expire le :</strong> {expiryDate}
          </p>
        </div>
      </div>
    </div>
  );
}
