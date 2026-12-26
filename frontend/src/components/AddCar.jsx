import { useState } from 'react';
import api from '../services/api';

const fields = [
  { name: 'brand', label: 'Marque', placeholder: 'Ford' },
  { name: 'model', label: 'Modèle', placeholder: 'Mustang' },
  { name: 'color', label: 'Couleur', placeholder: 'Rouge' },
  { name: 'registerNumber', label: 'Immatriculation', placeholder: 'ADF-1121' },
  { name: 'year', label: 'Année', placeholder: '2024' },
  { name: 'price', label: 'Prix (MAD)', placeholder: '59000' },
];

export default function AddCar({ onAdded }) {
  const [form, setForm] = useState({ brand: '', model: '', color: '', registerNumber: '', year: '', price: '' });
  const [error, setError] = useState('');

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/api/cars', {
        ...form,
        year: parseInt(form.year),
        price: parseInt(form.price),
      });
      setForm({ brand: '', model: '', color: '', registerNumber: '', year: '', price: '' });
      onAdded();
    } catch (err) {
      setError("Erreur lors de l'ajout du véhicule.");
    }
  };

  return (
    <div className="card">
      <h3 className="card-title">➕ Ajouter un véhicule</h3>
      <form onSubmit={handleSubmit}>
        <div className="form-grid">
          {fields.map(f => (
            <div className="form-group" key={f.name} style={{ marginBottom: 0 }}>
              <label>{f.label}</label>
              <input
                className="input"
                name={f.name}
                placeholder={f.placeholder}
                value={form[f.name]}
                onChange={handleChange}
              />
            </div>
          ))}
        </div>
        <button className="btn btn-primary" type="submit" style={{ width: 'auto', padding: '11px 24px' }}>
          Ajouter le véhicule
        </button>
        {error && <div className="error-text">{error}</div>}
      </form>
    </div>
  );
}
