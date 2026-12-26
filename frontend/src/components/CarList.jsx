import { useEffect, useState } from 'react';
import api from '../services/api';

function OwnerName({ href }) {
  const [name, setName] = useState('...');

  useEffect(() => {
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

export default function CarList({ refreshTrigger }) {
  const [cars, setCars] = useState([]);
  const [error, setError] = useState('');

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
                <th>Immatriculation</th><th>Année</th><th>Prix</th><th>Propriétaire</th><th></th>
              </tr>
            </thead>
            <tbody>
              {cars.map(car => (
                <tr key={car._links.self.href}>
                  <td><strong>{car.brand}</strong></td>
                  <td>{car.model}</td>
                  <td><span className="badge">{car.color}</span></td>
                  <td>{car.registerNumber}</td>
                  <td>{car.year}</td>
                  <td className="price-tag">{car.price.toLocaleString()} MAD</td>
                  <td><OwnerName href={car._links.owner.href} /></td>
                  <td>
                    <button className="btn btn-danger" onClick={() => handleDelete(car._links.self.href)}>
                      Supprimer
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
