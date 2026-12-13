export const DOCUMENT_CATEGORIES = [
  { value: 'DRIVING_LICENCE', label: 'Driving Licence' },
  { value: 'VEHICLE_INSURANCE', label: 'Vehicle Insurance' },
  { value: 'PUC_CERTIFICATE', label: 'PUC Certificate' },
  { value: 'PASSPORT', label: 'Passport' },
  { value: 'VEHICLE_REGISTRATION', label: 'Vehicle Registration' },
  { value: 'IDENTITY_DOCUMENT', label: 'Identity Document' },
  { value: 'WARRANTY', label: 'Warranty' },
  { value: 'OTHER', label: 'Other' }
];

export function formatDate(dateStr) {
  if (!dateStr) return '—';
  const date = new Date(dateStr);
  if (Number.isNaN(date.getTime())) return dateStr;
  return date.toLocaleDateString('en-US', {
    month: 'short',
    day: '2-digit',
    year: 'numeric'
  });
}

export function formatDateTime(dateTimeStr) {
  if (!dateTimeStr) return '—';
  const date = new Date(dateTimeStr);
  if (Number.isNaN(date.getTime())) return dateTimeStr;
  return date.toLocaleString('en-US', {
    month: 'short',
    day: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
}

export function getInitials(name) {
  if (!name) return 'U';
  const parts = name.trim().split(/\s+/);
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}
