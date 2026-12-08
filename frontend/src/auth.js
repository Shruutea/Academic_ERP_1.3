// Stores the logged-in user (JWT + role) in localStorage so a page refresh keeps you logged in.
const KEY = 'erp_auth';

export function saveAuth(auth) {
  localStorage.setItem(KEY, JSON.stringify(auth));
}

export function getAuth() {
  const raw = localStorage.getItem(KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function clearAuth() {
  localStorage.removeItem(KEY);
}

export function homePathFor(role) {
  if (role === 'ADMIN') return '/admin';
  if (role === 'STUDENT') return '/student';
  return '/login';
}
