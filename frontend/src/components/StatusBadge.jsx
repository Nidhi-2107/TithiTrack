export default function StatusBadge({ status }) {
  if (status === 'ACTIVE') {
    return <span className="badge badge-active">Active</span>;
  }
  if (status === 'EXPIRING_SOON') {
    return <span className="badge badge-expiring">Expiring Soon</span>;
  }
  if (status === 'EXPIRED') {
    return <span className="badge badge-expired">Expired</span>;
  }
  if (status === 'SENT') {
    return <span className="badge badge-active">Sent</span>;
  }
  if (status === 'FAILED') {
    return <span className="badge badge-expired">Failed</span>;
  }
  return <span className="badge badge-info">{status}</span>;
}
