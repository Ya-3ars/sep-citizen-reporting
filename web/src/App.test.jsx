import { test, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import App from './App';
import * as api from './api';
vi.mock('./ReportMap', () => ({ default: () => <div>Karte</div> }));
test('shows empty state after loading', async () => {
  vi.spyOn(api, 'fetchReports').mockResolvedValue([]);
  render(<App />);
  expect(await screen.findByText('Noch keine Meldungen vorhanden.')).toBeVisible();
});
test('renders citizen HTML as literal text', async () => {
  vi.spyOn(api, 'fetchReports').mockResolvedValue([
    {
      id: 1,
      description: '<script>alert(1)</script>',
      category: 'DEFECT',
      status: 'OPEN',
      latitude: 0,
      longitude: 0,
      createdAt: '2026-12-06T12:00:00Z',
    },
  ]);
  const { container } = render(<App />);
  expect(await screen.findByText('<script>alert(1)</script>')).toBeVisible();
  expect(container.querySelector('script')).toBeNull();
  expect(screen.getByRole('link', { name: /^Meldung 000001:/ })).toBeVisible();
  expect(screen.getByRole('columnheader', { name: 'Kategorie' })).toBeVisible();
  expect(screen.queryByRole('columnheader', { name: 'Ort / Foto' })).toBeNull();
});
