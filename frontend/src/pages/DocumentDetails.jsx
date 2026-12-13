import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Edit2, Trash2 } from 'lucide-react';
import { documentService } from '../services/documentService';
import { formatDate } from '../utils/constants';
import StatusBadge from '../components/StatusBadge';
import LoadingSpinner from '../components/LoadingSpinner';
import ConfirmDialog from '../components/ConfirmDialog';

export default function DocumentDetails() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [doc, setDoc] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    documentService.getById(id)
      .then(setDoc)
      .catch(() => setError('Document not found or inaccessible.'))
      .finally(() => setLoading(false));
  }, [id]);

  const handleDelete = async () => {
    setDeleting(true);
    try {
      await documentService.remove(id);
      navigate('/documents');
    } catch {
      setError('Failed to delete document.');
      setDeleting(false);
    }
  };

  if (loading) return <LoadingSpinner text="Loading document details..." />;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div style={{ maxWidth: 720 }}>
      <button type="button" className="btn btn-secondary" style={{ marginBottom: 18 }} onClick={() => navigate('/documents')}>
        <ArrowLeft size={16} /> Back to Documents
      </button>

      <div className="card" style={{ padding: 28 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 12, flexWrap: 'wrap', marginBottom: 20 }}>
          <div>
            <h1 style={{ fontSize: 22, fontWeight: 700, marginBottom: 6 }}>{doc.title}</h1>
            <StatusBadge status={doc.status} />
          </div>
          <div style={{ display: 'flex', gap: 8 }}>
            <button type="button" className="btn btn-secondary" onClick={() => navigate(`/documents/${doc.id}/edit`)}>
              <Edit2 size={15} /> Edit
            </button>
            <button type="button" className="btn btn-danger" onClick={() => setConfirmOpen(true)}>
              <Trash2 size={15} /> Delete
            </button>
          </div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 16, padding: '18px 0', borderTop: '1px solid var(--border-color)', borderBottom: '1px solid var(--border-color)' }}>
          <div>
            <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>Category</div>
            <div style={{ fontSize: 14, fontWeight: 600, marginTop: 2 }}>{doc.categoryDisplayName}</div>
          </div>
          <div>
            <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>Document Number</div>
            <div style={{ fontSize: 14, fontWeight: 600, marginTop: 2 }}>{doc.documentNumber || '—'}</div>
          </div>
          <div>
            <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>Issue Date</div>
            <div style={{ fontSize: 14, fontWeight: 600, marginTop: 2 }}>{formatDate(doc.issueDate)}</div>
          </div>
          <div>
            <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>Expiry Date</div>
            <div style={{ fontSize: 14, fontWeight: 600, marginTop: 2 }}>
              {formatDate(doc.expiryDate)} ({doc.daysRemaining >= 0 ? `${doc.daysRemaining} days left` : `${Math.abs(doc.daysRemaining)} days ago`})
            </div>
          </div>
        </div>

        <div style={{ marginTop: 18 }}>
          <div style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 4 }}>Notes</div>
          <p style={{ fontSize: 14, color: 'var(--text-secondary)', whiteSpace: 'pre-wrap' }}>
            {doc.notes || 'No notes added.'}
          </p>
        </div>
      </div>

      <ConfirmDialog
        open={confirmOpen}
        title="Delete Document"
        message={`Are you sure you want to delete "${doc.title}"?`}
        onConfirm={handleDelete}
        onCancel={() => setConfirmOpen(false)}
        loading={deleting}
      />
    </div>
  );
}
