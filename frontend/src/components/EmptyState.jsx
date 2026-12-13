import { FileText } from 'lucide-react';

export default function EmptyState({ title, description, action }) {
  return (
    <div style={{ textAlign: 'center', padding: '40px 24px', color: 'var(--text-secondary)' }}>
      <div style={{
        width: 48,
        height: 48,
        borderRadius: '50%',
        background: 'var(--stat-blue-bg)',
        color: 'var(--navy-primary)',
        display: 'inline-flex',
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: 12
      }}>
        <FileText size={22} />
      </div>
      <h3 style={{ fontSize: 16, fontWeight: 600, color: 'var(--text-primary)', marginBottom: 6 }}>{title}</h3>
      <p style={{ fontSize: 13, color: 'var(--text-muted)', maxWidth: 360, margin: '0 auto 18px' }}>{description}</p>
      {action}
    </div>
  );
}
