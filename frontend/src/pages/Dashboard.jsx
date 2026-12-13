import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  AlertCircle,
  ArrowRight,
  Calendar,
  CheckCircle2,
  Clock,
  FileText,
  Plus
} from 'lucide-react';
import { dashboardService } from '../services/dashboardService';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import StatusBadge from '../components/StatusBadge';
import { formatDate } from '../utils/constants';

export default function Dashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    dashboardService.getSummary()
      .then(setSummary)
      .catch(() => setError('Failed to load dashboard summary.'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner text="Loading dashboard..." />;
  if (error) return <div className="alert alert-error">{error}</div>;

  const firstName = user?.name?.split(' ')[0] || 'there';

  return (
    <div>
      <div className="welcome-header">
        <h1>Welcome back, {firstName}!</h1>
        <p>Here&apos;s a quick overview of your documents.</p>
      </div>

      {/* 4 Summary Stat Cards */}
      <div className="stats-grid">
        <div className="stat-card blue">
          <div className="stat-icon"><FileText size={20} /></div>
          <div>
            <div className="stat-value">{summary.totalDocuments}</div>
            <div className="stat-label">Total Documents</div>
          </div>
        </div>

        <div className="stat-card green">
          <div className="stat-icon"><CheckCircle2 size={20} /></div>
          <div>
            <div className="stat-value">{summary.activeDocuments}</div>
            <div className="stat-label">Active Documents</div>
          </div>
        </div>

        <div className="stat-card amber">
          <div className="stat-icon"><Clock size={20} /></div>
          <div>
            <div className="stat-value">{summary.expiringSoonDocuments}</div>
            <div className="stat-label">Expiring Soon (within 30 days)</div>
          </div>
        </div>

        <div className="stat-card red">
          <div className="stat-icon"><AlertCircle size={20} /></div>
          <div>
            <div className="stat-value">{summary.expiredDocuments}</div>
            <div className="stat-label">Expired Documents</div>
          </div>
        </div>
      </div>

      {summary.totalDocuments === 0 ? (
        <div className="card">
          <EmptyState
            title="No documents tracked yet"
            description="Add your driving licence, vehicle insurance, PUC certificate, or passport to start receiving automated expiry reminders."
            action={
              <button type="button" className="btn btn-primary" onClick={() => navigate('/documents/new')}>
                <Plus size={16} /> Add Your First Document
              </button>
            }
          />
        </div>
      ) : (
        <>
          <div className="dashboard-grid">
            {/* Upcoming Expirations */}
            <div className="card">
              <div className="card-header">
                <div className="card-title">
                  <Calendar size={17} color="var(--navy-primary)" />
                  <span>Upcoming Expirations</span>
                </div>
                <Link to="/documents?sortBy=expiryDate&direction=asc" className="view-all-link">
                  View All <ArrowRight size={14} />
                </Link>
              </div>
              <div className="doc-list">
                {summary.upcomingExpirations.length === 0 ? (
                  <p style={{ padding: 20, fontSize: 13, color: 'var(--text-muted)' }}>No upcoming expirations.</p>
                ) : (
                  summary.upcomingExpirations.map((doc) => (
                    <Link key={doc.id} to={`/documents/${doc.id}`} className="doc-list-item">
                      <div className="doc-item-left">
                        <div className="doc-item-icon"><FileText size={16} /></div>
                        <div>
                          <div className="doc-item-title">{doc.title}</div>
                          <div className="doc-item-meta">
                            Expires on {formatDate(doc.expiryDate)} • {doc.daysRemaining} days left
                          </div>
                        </div>
                      </div>
                      <span className={`badge ${doc.daysRemaining <= 30 ? 'badge-expiring' : 'badge-info'}`}>
                        {doc.daysRemaining} days
                      </span>
                    </Link>
                  ))
                )}
              </div>
            </div>

            {/* Recent Documents */}
            <div className="card">
              <div className="card-header">
                <div className="card-title">
                  <Clock size={17} color="var(--navy-primary)" />
                  <span>Recent Documents</span>
                </div>
                <Link to="/documents?sortBy=createdAt&direction=desc" className="view-all-link">
                  View All <ArrowRight size={14} />
                </Link>
              </div>
              <div className="doc-list">
                {summary.recentDocuments.map((doc) => (
                  <Link key={doc.id} to={`/documents/${doc.id}`} className="doc-list-item">
                    <div className="doc-item-left">
                      <div className="doc-item-icon"><FileText size={16} /></div>
                      <div>
                        <div className="doc-item-title">{doc.title}</div>
                        <div className="doc-item-meta">Added on {formatDate(doc.createdAt)}</div>
                      </div>
                    </div>
                    <StatusBadge status={doc.status} />
                  </Link>
                ))}
              </div>
            </div>
          </div>

          <div className="dashboard-grid">
            {/* Expired Documents */}
            <div className="card" style={{ borderColor: summary.overdueDocuments.length > 0 ? '#fecaca' : 'var(--border-color)' }}>
              <div className="card-header" style={{ background: summary.overdueDocuments.length > 0 ? 'var(--stat-red-bg)' : 'transparent' }}>
                <div className="card-title">
                  <AlertCircle size={17} color="var(--stat-red-fg)" />
                  <span>Expired Documents</span>
                </div>
                <Link to="/documents?status=EXPIRED" className="view-all-link">
                  View All <ArrowRight size={14} />
                </Link>
              </div>
              <div className="doc-list">
                {summary.overdueDocuments.length === 0 ? (
                  <p style={{ padding: 20, fontSize: 13, color: 'var(--text-muted)' }}>
                    Great! You have no expired documents.
                  </p>
                ) : (
                  summary.overdueDocuments.map((doc) => (
                    <Link key={doc.id} to={`/documents/${doc.id}`} className="doc-list-item">
                      <div className="doc-item-left">
                        <div className="doc-item-icon" style={{ background: 'var(--stat-red-bg)', color: 'var(--stat-red-fg)' }}>
                          <AlertCircle size={16} />
                        </div>
                        <div>
                          <div className="doc-item-title">{doc.title}</div>
                          <div className="doc-item-meta" style={{ color: 'var(--stat-red-fg)' }}>
                            Expired on {formatDate(doc.expiryDate)} • {Math.abs(doc.daysRemaining)} days ago
                          </div>
                        </div>
                      </div>
                      <StatusBadge status={doc.status} />
                    </Link>
                  ))
                )}
              </div>
            </div>

            {/* Add New Document CTA */}
            <button type="button" className="cta-card" onClick={() => navigate('/documents/new')}>
              <div className="cta-plus">
                <Plus size={24} />
              </div>
              <div>
                <div className="cta-title">Add New Document</div>
                <div className="cta-subtitle">Keep track of your important documents</div>
              </div>
            </button>
          </div>
        </>
      )}
    </div>
  );
}
