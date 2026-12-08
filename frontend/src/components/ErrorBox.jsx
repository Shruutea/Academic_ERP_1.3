// Shows { message, details[] } coming from the backend's ErrorResponse.
export default function ErrorBox({ error, onClose }) {
  if (!error) return null;
  return (
    <div className="alert alert-error">
      <div className="alert-head">
        <strong>{error.message}</strong>
        {onClose && <button className="close" onClick={onClose} aria-label="Close">×</button>}
      </div>
      {error.details && error.details.length > 0 && (
        <ul>
          {error.details.map((d, i) => <li key={i}>{d}</li>)}
        </ul>
      )}
    </div>
  );
}
