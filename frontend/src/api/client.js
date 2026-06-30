import axios from 'axios';

const TOKEN_KEY = 'employee-ai-token';
const USER_KEY = 'employee-ai-user';

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
});

export function getStoredAuth() {
  const token = localStorage.getItem(TOKEN_KEY);
  const userRaw = localStorage.getItem(USER_KEY);
  return {
    token,
    user: userRaw ? JSON.parse(userRaw) : null,
  };
}

export function storeAuth(token, user) {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
  setAuthToken(token);
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  setAuthToken(null);
}

export function setAuthToken(token) {
  if (token) {
    api.defaults.headers.common.Authorization = `Bearer ${token}`;
  } else {
    delete api.defaults.headers.common.Authorization;
  }
}

const stored = getStoredAuth();
setAuthToken(stored.token);

export function apiError(error) {
  return error?.response?.data?.detail || error?.message || 'Request failed';
}
