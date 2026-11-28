import axios from 'axios';

export const TOKEN_KEY = 'activaapp_access_token';

const api = axios.create({
  baseURL: '/api/v1'
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem(TOKEN_KEY);
    }
    return Promise.reject(error);
  }
);

export function extraerMensaje(error) {
  return error.response?.data?.message || 'Ocurrió un error inesperado. Intenta nuevamente.';
}

export default api;
