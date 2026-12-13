import { Link } from 'react-router-dom';

export default function NotFound() {
  return (
    <div className="auth-page">
      <div className="auth-card" style={{ textAlign: 'center' }}>
        <h1 style={{ fontSize: 48, fontWeight: 700, color: 'var(--navy-primary)' }}>404</h1>
        <p style={{ fontSize: 15, color: 'var(--text-secondary)', margin: '8px 0 20px' }}>
          The page you are looking for does not exist.
        </p>
        <Link to="/dashboard" className="btn btn-primary">
          Back to Dashboard
        </Link>
      </div>
    </div>
  );
}
