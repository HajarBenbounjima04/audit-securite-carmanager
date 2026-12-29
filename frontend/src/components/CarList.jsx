import { useEffect, useState } from 'react';
import api from '../services/api';

function OwnerName({ href }) {
  const [name, setName] = useState('...');

  useEffect(() => {
    if (!href) {
      setName('—');
      return undefined;
    }
    let active = true;
    api.get(href.replace('http://localhost:8081', ''))
      .then(res => {
        if (active) setName(`${res.data.firstname} ${res.data.lastname}`);
      })
      .catch(() => { if (active) setName('—'); });
    return () => { active = false; };
  }, [href]);

  return <span>{name}</span>;
}

const emptyCarForm = { brand: '', model: '', color: '', registerNumber: '', year: '', price: '' };

function apiPath(href) {
  return href.replace('http://localhost:8081', '');
}

export default function CarList({ refreshTrigger, isAdmin }) {
  const [cars, setCars] = useState([]);
  const [error, setError] = useState('');
  const [editingHref, setEditingHref] = useState(null);
  const [editForm, setEditForm] = useState(emptyCarForm);

  const fetchCars = async () => {
    try {
      const res = await api.get('/api/cars');
      setCars(res.data._embedded ? res.data._embedded.cars : []);
    } catch (err) {
      setError('Erreur de chargement des voitures');
    }
  };

  useEffect(() => { fetchCars(); }, [refreshTrigger]);

  const handleDelete = async (selfLink) => {
    if (!confirm('Supprimer ce véhicule ?')) return;
    try {
      await api.delete(selfLink.replace('http://localhost:8081', ''));
      fetchCars();
    } catch (err) {
      alert('Suppression refusée (réservée aux administrateurs)');
    }
  };

  const startEdit = (car) => {
    setEditingHref(car._links.self.href);
    setEditForm({
      brand: car.brand || '',
      model: car.model || '',
      color: car.color || '',
      registerNumber: car.registerNumber || '',
      year: car.year ?? '',
      price: car.price ?? '',
    });
    setError('');
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.patch(apiPath(editingHref), {
        ...editForm,
        year: parseInt(editForm.year, 10),
        price: parseFloat(editForm.price),
      });
      setEditingHref(null);
      setEditForm(emptyCarForm);
      fetchCars();
    } catch (err) {
      setError('Erreur lors de la modification du véhicule.');
    }
  };

  const updateField = (e) => {
    setEditForm({ ...editForm, [e.target.name]: e.target.value });
  };

  const renderEditInput = (name, label, type = 'text') => (
    <input
      className="input"
      aria-label={label}
      name={name}
      type={type}
      value={editForm[name]}
      onChange={updateField}
      required
    />
  );

  return (
    <div className="card">
      <h3 className="card-title">🚗 Véhicules enregistrés</h3>
      {error && <div className="error-text">{error}</div>}

      {cars.length === 0 && !error ? (
        <div className="empty-state">Aucun véhicule pour le moment.</div>
      ) : (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Marque</th><th>Modèle</th><th>Couleur</th>
                <th>Immatriculation</th><th>Année</th><th>Prix</th><th>Propriétaire</th>{isAdmin && <th>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {cars.map(car => {
                const selfHref = car._links.self.href;
                const isEditing = editingHref === selfHref;
                return (
                  <tr key={selfHref}>
                    <td>{isEditing ? renderEditInput('brand', 'Marque') : <strong>{car.brand}</strong>}</td>
                    <td>{isEditing ? renderEditInput('model', 'Modèle') : car.model}</td>
                    <td>{isEditing ? renderEditInput('color', 'Couleur') : <span className="badge">{car.color}</span>}</td>
                    <td>{isEditing ? renderEditInput('registerNumber', 'Immatriculation') : car.registerNumber}</td>
                    <td>{isEditing ? renderEditInput('year', 'Année', 'number') : car.year}</td>
                    <td className="price-tag">{isEditing ? renderEditInput('price', 'Prix (MAD)', 'number') : `${(car.price || 0).toLocaleString()} MAD`}</td>
                    <td><OwnerName href={car._links.owner.href} /></td>
                    {isAdmin && (
                      <td>
                        {isEditing ? (
                          <form onSubmit={handleUpdate} style={{ display: 'flex', gap: 8 }}>
                            <button className="btn btn-primary" type="submit">Enregistrer</button>
                            <button className="btn btn-ghost" type="button" onClick={() => setEditingHref(null)}>Annuler</button>
                          </form>
                        ) : (
                          <div style={{ display: 'flex', gap: 8 }}>
                            <button className="btn btn-primary" onClick={() => startEdit(car)}>Modifier</button>
                            <button className="btn btn-danger" onClick={() => handleDelete(selfHref)}>Supprimer</button>
                          </div>
                        )}
                      </td>
                    )}
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
