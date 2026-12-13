import { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Edit2, Eye, Plus, RefreshCw, Search, Trash2, X } from 'lucide-react';
import { documentService } from '../services/documentService';
import { DOCUMENT_CATEGORIES, formatDate } from '../utils/constants';
import StatusBadge from '../components/StatusBadge';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import ConfirmDialog from '../components/ConfirmDialog';

export default function Documents() {
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();

  const [search, setSearch] = useState(searchParams.get('search') || '');
  const [category, setCategory] = useState(searchParams.get('category') || '');
  const [status, setStatus] = useState(searchParams.get('status') || '');
  const [sortBy, setSortBy] = useState(searchParams.get('sortBy') || 'expiryDate');
  const [direction, setDirection] = useState(searchParams.get('direction') || 'asc');
  const [page, setPage] = useState(0);

  const [data, setData] = useState({ content: [], totalElements: 0, totalPages: 0, page: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [feedback, setFeedback] = useState('');

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const [renewTarget, setRenewTarget] = useState(null);
  const [renewForm, setRenewForm] = useState({ issueDate: '', expiryDate: '' });
  const [renewing, setRenewing] = useState(false);
  const [renewError, setRenewError] = useState('');

  const fetchDocuments = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await documentService.list({
        search,
        category,
        status,
        sortBy,
        direction,
        page,
        size: 10
      });
      setData(res);
    } catch {
      setError('Failed to load documents.');
    } finally {
      setLoading(false);
    }
  }, [search, category, status, sortBy, direction, page]);

  useEffect(() => {
    fetchDocuments();
  }, [fetchDocuments]);

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await documentService.remove(deleteTarget.id);
      setDeleteTarget(null);
      setFeedback('Document deleted successfully.');
      fetchDocuments();
    } catch {
      setError('Failed to delete document.');
    } finally {
      setDeleting(false);
    }
  };

  const openRenewModal = (doc) => {
    setRenewTarget(doc);
    setRenewForm({ issueDate: doc.issueDate, expiryDate: doc.expiryDate });
    setRenewError('');
  };

  const handleRenewSubmit = async (e) => {
    e.preventDefault();
    setRenewError('');
    if (renewForm.expiryDate < renewForm.issueDate) {
      setRenewError('New expiry date cannot be earlier than issue date.');
      return;
    }
    setRenewing(true);
    try {
      await documentService.renew(renewTarget.id, renewForm);
      setRenewTarget(null);
      setFeedback('Document renewed successfully.');
      fetchDocuments();
    } catch (err) {
      setRenewError(err.response?.data?.message || 'Failed to renew document.');
    } finally {
      setRenewing(false);
    }
  };

  const clearFilters = () => {
    setSearch('');
    setCategory('');
    setStatus('');
    setSortBy('expiryDate');
    setDirection('asc');
    setPage(0);
    setSearchParams({});
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20, flexWrap: 'wrap', gap: 12 }}>
        <div>
          <h1 style={{ fontSize: 24, fontWeight: 700 }}>Manage Documents</h1>
          <p style={{ fontSize: 13, color: 'var(--text-muted)' }}>Search, filter, renew, and manage all your tracked documents.</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => navigate('/documents/new')}>
          <Plus size={16} /> Add Document
        </button>
      </div>

      {feedback && <div className="alert alert-success">{feedback}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <div className="table-toolbar">
          <div className="topbar-search" style={{ maxWidth: 280 }}>
            <Search size={16} />
            <input
              type="text"
              placeholder="Search by title or number..."
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(0); }}
            />
          </div>

          <div className="filter-group">
            <select
              className="form-control"
              style={{ width: 'auto', padding: '8px 12px', fontSize: 13 }}
              value={category}
              onChange={(e) => { setCategory(e.target.value); setPage(0); }}
              aria-label="Filter by category"
            >
              <option value="">All Categories</option>
              {DOCUMENT_CATEGORIES.map((c) => (
                <option key={c.value} value={c.value}>{c.label}</option>
              ))}
            </select>

            <select
              className="form-control"
              style={{ width: 'auto', padding: '8px 12px', fontSize: 13 }}
              value={status}
              onChange={(e) => { setStatus(e.target.value); setPage(0); }}
              aria-label="Filter by status"
            >
              <option value="">All Statuses</option>
              <option value="ACTIVE">Active</option>
              <option value="EXPIRING_SOON">Expiring Soon</option>
              <option value="EXPIRED">Expired</option>
            </select>

            <select
              className="form-control"
              style={{ width: 'auto', padding: '8px 12px', fontSize: 13 }}
              value={`${sortBy}:${direction}`}
              onChange={(e) => {
                const [s, d] = e.target.value.split(':');
                setSortBy(s);
                setDirection(d);
                setPage(0);
              }}
              aria-label="Sort documents"
            >
              <option value="expiryDate:asc">Expiry Date (Soonest)</option>
              <option value="expiryDate:desc">Expiry Date (Latest)</option>
              <option value="createdAt:desc">Recently Added</option>
            </select>

            {(search || category || status) && (
              <button type="button" className="btn btn-secondary" style={{ padding: '8px 12px', fontSize: 13 }} onClick={clearFilters}>
                Reset
              </button>
            )}
          </div>
        </div>

        {loading ? (
          <LoadingSpinner text="Loading documents..." />
        ) : data.content.length === 0 ? (
          <EmptyState
            title="No documents found"
            description="Try adjusting your search or filters, or add a new document."
            action={
              <button type="button" className="btn btn-primary" onClick={() => navigate('/documents/new')}>
                <Plus size={16} /> Add Document
              </button>
            }
          />
        ) : (
          <>
            <div className="table-responsive">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Document Title</th>
                    <th>Category</th>
                    <th>Document No.</th>
                    <th>Issue Date</th>
                    <th>Expiry Date</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((doc) => (
                    <tr key={doc.id}>
                      <td style={{ fontWeight: 600 }}>
                        <Link to={`/documents/${doc.id}`} style={{ color: 'var(--navy-primary)' }}>
                          {doc.title}
                        </Link>
                      </td>
                      <td>{doc.categoryDisplayName}</td>
                      <td>{doc.documentNumber || '—'}</td>
                      <td>{formatDate(doc.issueDate)}</td>
                      <td>{formatDate(doc.expiryDate)}</td>
                      <td><StatusBadge status={doc.status} /></td>
                      <td>
                        <div className="action-icons">
                          <button type="button" className="icon-btn" title="View" onClick={() => navigate(`/documents/${doc.id}`)}>
                            <Eye size={16} />
                          </button>
                          <button type="button" className="icon-btn" title="Edit" onClick={() => navigate(`/documents/${doc.id}/edit`)}>
                            <Edit2 size={16} />
                          </button>
                          <button type="button" className="icon-btn" title="Renew" onClick={() => openRenewModal(doc)}>
                            <RefreshCw size={16} />
                          </button>
                          <button type="button" className="icon-btn" title="Delete" onClick={() => setDeleteTarget(doc)} style={{ color: 'var(--stat-red-fg)' }}>
                            <Trash2 size={16} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="pagination-bar">
              <span>Page {data.page + 1} of {Math.max(1, data.totalPages)} ({data.totalElements} total)</span>
              <div style={{ display: 'flex', gap: 8 }}>
                <button
                  type="button"
                  className="btn btn-secondary"
                  style={{ padding: '6px 12px', fontSize: 13 }}
                  disabled={page === 0}
                  onClick={() => setPage((p) => p - 1)}
                >
                  Previous
                </button>
                <button
                  type="button"
                  className="btn btn-secondary"
                  style={{ padding: '6px 12px', fontSize: 13 }}
                  disabled={page + 1 >= data.totalPages}
                  onClick={() => setPage((p) => p + 1)}
                >
                  Next
                </button>
              </div>
            </div>
          </>
        )}
      </div>

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete Document"
        message={`Are you sure you want to delete "${deleteTarget?.title}"? This action cannot be undone.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />

      {renewTarget && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-box">
            <div className="modal-header">
              <h3 style={{ fontSize: 17, fontWeight: 700 }}>Renew Document</h3>
              <button type="button" className="icon-btn" onClick={() => setRenewTarget(null)} aria-label="Close">
                <X size={18} />
              </button>
            </div>
            <p style={{ fontSize: 13, color: 'var(--text-secondary)', marginBottom: 16 }}>
              Update validity dates for <strong>{renewTarget.title}</strong>.
            </p>
            {renewError && <div className="alert alert-error">{renewError}</div>}
            <form onSubmit={handleRenewSubmit}>
              <div className="form-group">
                <label className="form-label">New Issue Date <span className="required">*</span></label>
                <input
                  type="date"
                  className="form-control"
                  value={renewForm.issueDate}
                  onChange={(e) => setRenewForm((prev) => ({ ...prev, issueDate: e.target.value }))}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">New Expiry Date <span className="required">*</span></label>
                <input
                  type="date"
                  className="form-control"
                  value={renewForm.expiryDate}
                  onChange={(e) => setRenewForm((prev) => ({ ...prev, expiryDate: e.target.value }))}
                  required
                />
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setRenewTarget(null)} disabled={renewing}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={renewing}>
                  {renewing ? 'Saving...' : 'Save Renewal'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
