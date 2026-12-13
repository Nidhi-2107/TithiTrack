import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { documentService } from '../services/documentService';
import { DOCUMENT_CATEGORIES } from '../utils/constants';

export default function AddDocument() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    title: '',
    category: 'DRIVING_LICENCE',
    documentNumber: '',
    issueDate: '',
    expiryDate: '',
    notes: ''
  });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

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
      await documentService.create({
        ...form,
        title: form.title.trim(),
        documentNumber: form.documentNumber.trim() || null,
        notes: form.notes.trim() || null
      });
      navigate('/documents');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add document.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{ maxWidth: 680 }}>
      <button type="button" className="btn btn-secondary" style={{ marginBottom: 18 }} onClick={() => navigate(-1)}>
        <ArrowLeft size={16} /> Back
      </button>

      <div className="card" style={{ padding: 28 }}>
        <h1 style={{ fontSize: 20, fontWeight: 700, marginBottom: 6 }}>Add a Document</h1>
        <p style={{ fontSize: 13, color: 'var(--text-muted)', marginBottom: 22 }}>
          Enter your document details to track its expiry and receive automated email reminders.
        </p>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label" htmlFor="doc-title">Document Title <span className="required">*</span></label>
            <input
              id="doc-title"
              name="title"
              type="text"
              className="form-control"
              placeholder="e.g., Honda City Vehicle Insurance"
              value={form.title}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label" htmlFor="doc-category">Category <span className="required">*</span></label>
              <select
                id="doc-category"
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
              <label className="form-label" htmlFor="doc-number">Document Number (optional)</label>
              <input
                id="doc-number"
                name="documentNumber"
                type="text"
                className="form-control"
                placeholder="e.g., MH12-2021004567"
                value={form.documentNumber}
                onChange={handleChange}
              />
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label" htmlFor="doc-issue">Issue Date <span className="required">*</span></label>
              <input
                id="doc-issue"
                name="issueDate"
                type="date"
                className="form-control"
                value={form.issueDate}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="doc-expiry">Expiry Date <span className="required">*</span></label>
              <input
                id="doc-expiry"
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
            <label className="form-label" htmlFor="doc-notes">Notes (optional)</label>
            <textarea
              id="doc-notes"
              name="notes"
              rows={3}
              className="form-control"
              placeholder="Renewal portal URL, agent contact, or policy notes..."
              value={form.notes}
              onChange={handleChange}
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10, marginTop: 12 }}>
            <button type="button" className="btn btn-secondary" onClick={() => navigate('/documents')}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Saving...' : 'Add Document'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
