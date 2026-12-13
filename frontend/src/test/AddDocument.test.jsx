import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, it, expect, vi } from 'vitest';
import AddDocument from '../pages/AddDocument';

vi.mock('../services/documentService', () => ({
  documentService: {
    create: vi.fn()
  }
}));

describe('AddDocument Page', () => {
  it('validates that expiry date cannot be earlier than issue date', () => {
    render(
      <MemoryRouter>
        <AddDocument />
      </MemoryRouter>
    );

    fireEvent.change(screen.getByLabelText(/Document Title/i), { target: { value: 'Passport' } });
    fireEvent.change(screen.getByLabelText(/Issue Date/i), { target: { value: '2026-06-01' } });
    fireEvent.change(screen.getByLabelText(/Expiry Date/i), { target: { value: '2026-05-01' } });
    fireEvent.click(screen.getByRole('button', { name: 'Add Document' }));

    expect(screen.getByText('Expiry date cannot be earlier than issue date.')).toBeInTheDocument();
  });
});
