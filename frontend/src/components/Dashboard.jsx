import { useEffect, useState } from 'react';
import api from '../services/api';

export default function Dashboard() {
  const [stats, setStats] = useState(null);

  useEffect(() => {
    const load = async () => {
      try {
        const [carsRes, ownersRes] = await Promise.all([
          api.get('/api/cars'),
          api.get('/api/owners'),
        ]);
        const cars = carsRes.data._embedded ? carsRes.data._embedded.cars : [];
        const owners = ownersRes.data._embedded ? ownersRes.data._embedded.owners : [];
        const totalValue = cars.reduce((s, c) => s + (c.price || 0), 0);
        const avgPrice = cars.length ? Math.round(totalValue / cars.length) : 0;
        setStats({
          totalCars: cars.length,
          totalOwners: owners.length,
          totalValue,
          avgPrice,
        });
      } catch (e) {
        setStats({ error: true });
      }
    };
    load();
  }, []);

  if (!stats) return <div className="card">Chargement...</div>;

  const cards = [
    { label: 'Véhicules enregistrés', value: stats.totalCars, icon: '🚗' },
    { label: 'Propriétaires', value: stats.totalOwners, icon: '👤' },
    { label: 'Valeur totale du parc', value: `${stats.totalValue?.toLocaleString()} MAD`, icon: '💰' },
    { label: 'Prix moyen', value: `${stats.avgPrice?.toLocaleString()} MAD`, icon: '📈' },
  ];

  return (
    <div>
      <h1 className="page-title">Tableau de bord</h1>
      <p className="page-subtitle">Vue d'ensemble de la flotte de véhicules.</p>
      <div className="stats-grid">
        {cards.map(c => (
          <div className="stat-card" key={c.label}>
            <div className="stat-icon">{c.icon}</div>
            <div>
              <div className="stat-value">{c.value}</div>
              <div className="stat-label">{c.label}</div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
