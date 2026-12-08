import { useNavigate } from 'react-router-dom';
import { googleLogout } from '@react-oauth/google';
import { getAuth, clearAuth } from '../auth';

export default function Navbar() {
  const navigate = useNavigate();
  const auth = getAuth();

  function logout() {
    googleLogout();
    clearAuth();
    navigate('/login');
  }

  return (
    <header className="navbar">
      <div className="brand">Academic ERP <span>· Course Selection</span></div>
      {auth && (
        <div className="nav-right">
          <span className={`role-badge role-${auth.role.toLowerCase()}`}>{auth.role}</span>
          <span className="nav-user">{auth.name || auth.email}</span>
          <button className="btn btn-light" onClick={logout}>Logout</button>
        </div>
      )}
    </header>
  );
}
