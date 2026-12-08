import { useState } from 'react';
import { Navigate, useNavigate, useSearchParams } from 'react-router-dom';
import { GoogleLogin } from '@react-oauth/google';
import { loginWithGoogle, getErrorInfo } from '../api';
import { saveAuth, getAuth, homePathFor } from '../auth';
import ErrorBox from '../components/ErrorBox';

export default function LoginPage() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const existing = getAuth();
  if (existing) {
    return <Navigate to={homePathFor(existing.role)} replace />;
  }

  // Google gives us an ID token ("credential"). We send it to OUR backend,
  // which verifies it and replies with our own JWT + the user's role.
  async function handleGoogleSuccess(credentialResponse) {
    setError(null);
    setLoading(true);
    try {
      const res = await loginWithGoogle(credentialResponse.credential);
      saveAuth(res.data);
      navigate(homePathFor(res.data.role), { replace: true });
    } catch (err) {
      setError(getErrorInfo(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-wrap">
      <div className="login-card">
        <h1>Academic ERP</h1>
        <p className="muted">Student Course Selection (1.3)</p>

        {params.get('expired') && (
          <div className="alert alert-info">Your session expired. Please sign in again.</div>
        )}
        <ErrorBox error={error} onClose={() => setError(null)} />

        <div className="google-btn">
          <GoogleLogin
            onSuccess={handleGoogleSuccess}
            onError={() => setError({ message: 'Google sign-in was cancelled or failed', details: [] })}
          />
        </div>
        {loading && <p className="muted">Signing you in…</p>}

        <p className="hint">Admins and registered students only.</p>
      </div>
    </div>
  );
}
