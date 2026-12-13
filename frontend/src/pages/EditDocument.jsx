import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { documentService } from '../services/documentService';
import { DOCUMENT_CATEGORIES } from '../utils/constants';
import LoadingSpinner from '../components/LoadingSpinner';

export default function EditDocument() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    title: '',
    category: 'DRIVING_LICENCE',
    documentNumber: '',
    issueDate: '',
    expiryDate: '',
    notes: ''
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    documentService.getById(id)
      .then((doc) => {
        setForm({
          title: doc.title || '',
          category: doc.category || 'OTHER',
          documentNumber: doc.documentNumber || '',
          issueDate: doc.issueDate || '',
          expiryDate: doc.expiryDate || '',
          notes: doc.notes || ''
        });
      })
      .catch(() => setError('Failed to load document.'))
      .finally(() => setLoading(false));
  }, [id]);

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!form.title.trim()) {
      setError('Document title is required.');
      return;
    }
    if (form.expiryDate < form.issueDate) {
      setError('Expiry date cannot be earlier than issue date.');
      return;
    }

    setSubmitting(true);
    try {
      await documentService.update(id, {
        ...form,
        title: form.title.trim(),
        documentNumber: form.documentNumber.trim() || null,
        notes: form.notes.trim() || null
      });
      navigate(`/documents/${id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update document.');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner text="Loading document..." />;

  return (
    <div style={{ maxWidth: 680 }}>
      <button type="button" className="btn btn-secondary" style={{ marginBottom: 18 }} onClick={() => navigate(-1)}>
        <ArrowLeft size={16} /> Back
      </button>

      <div className="card" style={{ padding: 28 }}>
        <h1 style={{ fontSize: 20, fontWeight: 700, marginBottom: 18 }}>Edit Document</h1>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label" htmlFor="edit-title">Document Title <span className="required">*</span></label>
            <input
              id="edit-title"
              name="title"
              type="text"
              className="form-control"
              value={form.title}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label" htmlFor="edit-category">Category <span className="required">*</span></label>
              <select
                id="edit-category"
                name="category"
                className="form-control"
                value={form.category}
                onChange={handleChange}
                required
              >
                {DOCUMENT_CATEGORIES.map((c) => (
                  <option key={c.value} value={c.value}>{c.label}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="edit-number">Document Number</label>
              <input
                id="edit-number"
                name="documentNumber"
                type="text"
                className="form-control"
                value={form.documentNumber}
                onChange={handleChange}
              />
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label" htmlFor="edit-issue">Issue Date <span className="required">*</span></label>
              <input
                id="edit-issue"
                name="issueDate"
                type="date"
                className="form-control"
                value={form.issueDate}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="edit-expiry">Expiry Date <span className="required">*</span></label>
              <input
                id="edit-expiry"
                name="expiryDate"
                type="date"
                className="form-control"
                value={form.expiryDate}
                onChange={handleChange}
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="edit-notes">Notes</label>
            <textarea
              id="edit-notes"
              name="notes"
              rows={3}
              className="form-control"
              value={form.notes}
              onChange={handleChange}
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10, marginTop: 12 }}>
            <button type="button" className="btn btn-secondary" onClick={() => navigate(-1)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Saving...' : 'Save Changes'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
