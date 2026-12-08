import axios from 'axios';
import { getAuth, clearAuth } from './auth';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
});

// Before every request: attach "Authorization: Bearer <jwt>"
api.interceptors.request.use((config) => {
  const auth = getAuth();
  if (auth && auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`;
  }
  return config;
});

// After every response: if the JWT is invalid/expired (401), log out and go to login.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const isLoginCall = error.config && error.config.url && error.config.url.includes('/api/auth/');
    if (error.response && error.response.status === 401 && !isLoginCall) {
      clearAuth();
      window.location.href = '/login?expired=1';
    }
    return Promise.reject(error);
  }
);

// Turns any axios error into { message, details } for display.
export function getErrorInfo(error) {
  if (!error.response) {
    return { message: 'Cannot reach the server. Is the backend running?', details: [] };
  }
  const data = error.response.data || {};
  return {
    message: data.message || `Request failed (${error.response.status})`,
    details: Array.isArray(data.details) ? data.details : [],
  };
}

// ---------- API calls ----------
export const loginWithGoogle = (idToken) => api.post('/api/auth/google', { idToken });

export const fetchCourses = () => api.get('/api/courses');
export const fetchRules = () => api.get('/api/courses/rules');

export const fetchMyProfile = () => api.get('/api/student/me');
export const saveMyCourses = (courseIds) => api.put('/api/student/courses', { courseIds });

export const fetchAllStudents = () => api.get('/api/admin/students');
export const fetchStudentSelection = (studentId) => api.get(`/api/admin/students/${studentId}/courses`);
export const resetStudentSelection = (studentId) => api.delete(`/api/admin/students/${studentId}/courses`);
export const fetchStudentsInCourse = (courseId) => api.get(`/api/admin/courses/${courseId}/students`);
