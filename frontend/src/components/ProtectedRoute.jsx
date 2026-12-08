import { Navigate } from 'react-router-dom';
import { getAuth } from '../auth';
import Navbar from './Navbar';

// Frontend RBAC: hides pages the user's role should not see.
// (The real protection is in the backend's SecurityConfig - this is only for UX.)
export default function ProtectedRoute({ role, children }) {
  const auth = getAuth();

  if (!auth) {
    return <Navigate to="/login" replace />;
  }

  if (auth.role !== role) {
    return (
      <>
        <Navbar />
        <main className="container">
          <div className="alert alert-error">
            <strong>Access denied.</strong> This page needs the {role} role, but you are logged in as {auth.role}.
          </div>
        </main>
      </>
    );
  }

  return (
    <>
      <Navbar />
      <main className="container">{children}</main>
    </>
  );
}
