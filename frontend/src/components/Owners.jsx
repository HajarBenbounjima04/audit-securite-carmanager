import { useEffect, useState } from 'react';
import api from '../services/api';

export default function Owners({ isAdmin }) {
  const [owners, setOwners] = useState([]);
  const [form, setForm] = useState({ firstname: '', lastname: '' });
  const [error, setError] = useState('');

  const fetchOwners = async () => {
    try {
      const res = await api.get('/api/owners');
      setOwners(res.data._embedded ? res.data._embedded.owners : []);
    } catch (e) {
      setError('Erreur de chargement des propriétaires');
    }
  };

  useEffect(() => { fetchOwners(); }, []);

  const handleAdd = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/api/owners', form);
      setForm({ firstname: '', lastname: '' });
      fetchOwners();
    } catch (e) {
      setError("Erreur lors de l'ajout (réservé aux administrateurs)");
    }
  };

  const handleDelete = async (href) => {
    if (!confirm('Supprimer ce propriétaire ?')) return;
    try {
      await api.delete(href.replace('http://localhost:8081', ''));
      fetchOwners();
    } catch (e) {
      alert('Suppression refusée (réservée aux administrateurs)');
    }
  };

  return (
    <div>
      <h1 className="page-title">Propriétaires</h1>
      <p className="page-subtitle">Liste des propriétaires enregistrés dans le système.</p>

      {isAdmin && (
        <div className="card">
          <h3 className="card-title">➕ Ajouter un propriétaire</h3>
          <form onSubmit={handleAdd}>
            <div className="form-grid">
              <div className="form-group" style={{ marginBottom: 0 }}>
                <label>Prénom</label>
                <input className="input" value={form.firstname}
                  onChange={e => setForm({ ...form, firstname: e.target.value })} />
              </div>
              <div className="form-group" style={{ marginBottom: 0 }}>
                <label>Nom</label>
                <input className="input" value={form.lastname}
                  onChange={e => setForm({ ...form, lastname: e.target.value })} />
              </div>
            </div>
            <button className="btn btn-primary" type="submit" style={{ width: 'auto', padding: '11px 24px' }}>
              Ajouter
            </button>
            {error && <div className="error-text">{error}</div>}
          </form>
        </div>
      )}

      <div className="card">
        <h3 className="card-title">👤 Liste des propriétaires</h3>
        <div className="table-wrap">
          <table className="data-table">
            <thead><tr><th>Prénom</th><th>Nom</th>{isAdmin && <th></th>}</tr></thead>
            <tbody>
              {owners.map(o => (
                <tr key={o._links.self.href}>
                  <td><strong>{o.firstname}</strong></td>
                  <td>{o.lastname}</td>
                  {isAdmin && (
                    <td>
                      <button className="btn btn-danger" onClick={() => handleDelete(o._links.self.href)}>
                        Supprimer
                      </button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
