import axios from 'axios';

const API_BASE = 'http://localhost:8081';

const api = axios.create({
  baseURL: API_BASE,
});

export function login(username, password) {
  return api.post('/login', { username, password });
}

export function setAuthToken(token) {
  if (token) {
    api.defaults.headers.common['Authorization'] = token;
  } else {
    delete api.defaults.headers.common['Authorization'];
  }
}

export default api;
