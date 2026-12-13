import { useEffect, useState } from 'react';
import { Bell, Mail } from 'lucide-react';
import { reminderService } from '../services/reminderService';
import { formatDate, formatDateTime } from '../utils/constants';
import StatusBadge from '../components/StatusBadge';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';

export default function Reminders() {
  const [history, setHistory] = useState([]);
  const [upcoming, setUpcoming] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([reminderService.getHistory(), reminderService.getUpcoming()])
      .then(([hist, upc]) => {
        setHistory(hist);
        setUpcoming(upc);
      })
      .catch(() => setError('Failed to load reminder data.'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner text="Loading reminders..." />;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div>
      <div style={{ marginBottom: 22 }}>
        <h1 style={{ fontSize: 24, fontWeight: 700 }}>Email Reminders</h1>
        <p style={{ fontSize: 13, color: 'var(--text-muted)' }}>
          Automated reminders are sent 30 days, 7 days, and 1 day before document expiry at 9:00 AM IST.
        </p>
      </div>

      {/* Upcoming Reminders */}
      <div className="card" style={{ marginBottom: 24 }}>
        <div className="card-header">
          <div className="card-title">
            <Bell size={17} color="var(--navy-primary)" />
            <span>Documents Due Within 30 Days ({upcoming.length})</span>
          </div>
        </div>
        {upcoming.length === 0 ? (
          <p style={{ padding: 20, fontSize: 13, color: 'var(--text-muted)' }}>
            No documents expiring within the next 30 days.
          </p>
        ) : (
          <div className="doc-list">
            {upcoming.map((doc) => (
              <div key={doc.id} className="doc-list-item">
                <div>
                  <div className="doc-item-title">{doc.title}</div>
                  <div className="doc-item-meta">
                    {doc.categoryDisplayName} • Expires {formatDate(doc.expiryDate)}
                  </div>
                </div>
                <span className="badge badge-expiring">{doc.daysRemaining} days left</span>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Reminder History */}
      <div className="card">
        <div className="card-header">
          <div className="card-title">
            <Mail size={17} color="var(--navy-primary)" />
            <span>Reminder Delivery History</span>
          </div>
        </div>

        {history.length === 0 ? (
          <EmptyState
            title="No reminders sent yet"
            description="Once your documents approach their 30, 7, or 1 day expiry window, automated email logs will appear here."
          />
        ) : (
          <div className="table-responsive">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Document Name</th>
                  <th>Expiry Date</th>
                  <th>Reminder Interval</th>
                  <th>Sent At</th>
                  <th>Delivery Status</th>
                </tr>
              </thead>
              <tbody>
                {history.map((item) => (
                  <tr key={item.id}>
                    <td style={{ fontWeight: 600 }}>{item.documentTitle}</td>
                    <td>{formatDate(item.expiryDate)}</td>
                    <td>{item.daysBefore} {item.daysBefore === 1 ? 'day' : 'days'} before</td>
                    <td>{formatDateTime(item.sentAt)}</td>
                    <td>
                      <StatusBadge status={item.status} />
                      {item.errorMessage && (
                        <div style={{ fontSize: 11, color: 'var(--stat-red-fg)', marginTop: 4 }}>
                          {item.errorMessage}
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
