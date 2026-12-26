const tabs = [
  { id: 'dashboard', label: 'Tableau de bord', icon: '📊' },
  { id: 'cars', label: 'Véhicules', icon: '🚗' },
  { id: 'owners', label: 'Propriétaires', icon: '👤' },
  { id: 'profile', label: 'Mon profil', icon: '⚙️' },
];

export default function Sidebar({ active, onChange }) {
  return (
    <nav className="sidebar">
      {tabs.map(t => (
        <button
          key={t.id}
          className={`sidebar-link ${active === t.id ? 'active' : ''}`}
          onClick={() => onChange(t.id)}
        >
          <span>{t.icon}</span> {t.label}
        </button>
      ))}
    </nav>
  );
}
