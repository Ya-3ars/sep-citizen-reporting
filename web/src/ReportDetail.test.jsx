import { test, expect, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import ReportDetail from './ReportDetail';
import * as api from './api';
import { formatDate } from './report';
vi.mock('./ReportMap', () => ({ default: () => <div>Karte</div> }));
const report = {
  id: 7,
  version: 0,
  description: 'Defekte Laterne',
  category: 'DEFECT',
  status: 'OPEN',
  latitude: 0,
  longitude: 0,
  createdAt: '2026-12-06T12:00:00Z',
  updatedAt: '2026-12-06T12:00:00Z',
  photoUrl: null,
};
function setup() {
  const callbacks = { onChange: vi.fn(), onDelete: vi.fn(), onClose: vi.fn(), onEditing: vi.fn() };
  render(<ReportDetail initial={report} {...callbacks} />);
  return callbacks;
}
test('validates required text and sends complete editable fields with version', async () => {
  const user = userEvent.setup(),
    callbacks = setup();
  const update = vi.spyOn(api, 'updateReport').mockResolvedValue({
    ...report,
    description: 'Korrigiert',
    status: 'RESOLVED',
    version: 1,
    updatedAt: '2026-12-07T14:30:00Z',
  });
  expect(screen.getByRole('heading', { name: 'Meldung 000007' })).toBeVisible();
  expect(screen.getByText('bearbeitet: original')).toBeVisible();
  await user.click(screen.getByText('Bearbeiten'));
  expect(screen.getAllByRole('option').map((option) => option.textContent)).toEqual([
    'Defekt',
    'Schaden',
    'Verunreinigung',
    'Parkverstoß',
    'Offen',
    'In Bearbeitung',
    'Erledigt',
  ]);
  await user.selectOptions(screen.getByLabelText('Kategorie'), 'PARKING');
  await user.clear(screen.getByLabelText('Beschreibung'));
  await user.click(screen.getByText('Speichern'));
  expect(update).not.toHaveBeenCalled();
  expect(screen.getByText('Bitte geben Sie eine Beschreibung ein.')).toBeVisible();
  await user.type(screen.getByLabelText('Beschreibung'), ' Korrigiert ');
  await user.selectOptions(screen.getByLabelText('Status'), 'RESOLVED');
  await user.click(screen.getByText('Speichern'));
  expect(update).toHaveBeenCalledWith(7, {
    description: 'Korrigiert',
    category: 'PARKING',
    status: 'RESOLVED',
    version: 0,
  });
  await waitFor(() => expect(callbacks.onChange).toHaveBeenCalled());
  expect(screen.getByRole('status')).toHaveTextContent('Änderungen gespeichert.');
  expect(screen.getByText('bearbeitet:', { exact: false })).toHaveTextContent(
    formatDate('2026-12-07T14:30:00Z'),
  );
  expect(screen.queryByText('bearbeitet: original')).not.toBeInTheDocument();
});
test('stale write keeps the draft and reload is explicit', async () => {
  const user = userEvent.setup();
  setup();
  vi.spyOn(api, 'updateReport').mockRejectedValue(
    new api.ApiError('Andere Änderung', 409, 'VERSION_CONFLICT'),
  );
  await user.click(screen.getByText('Bearbeiten'));
  await user.type(screen.getByLabelText('Beschreibung'), ' mein Entwurf');
  await user.click(screen.getByText('Speichern'));
  expect(await screen.findByText(/Ihre Eingaben bleiben/)).toBeVisible();
  expect(screen.getByLabelText('Beschreibung')).toHaveValue('Defekte Laterne mein Entwurf');
});
test('delete requires confirmation; cancellation sends no request', async () => {
  const user = userEvent.setup(),
    callbacks = setup();
  const remove = vi.spyOn(api, 'deleteReport').mockResolvedValue(null);
  await user.click(screen.getByText('Meldung löschen'));
  expect(screen.getByRole('dialog')).toBeVisible();
  await user.click(screen.getByText('Abbrechen'));
  expect(remove).not.toHaveBeenCalled();
  await user.click(screen.getByText('Meldung löschen'));
  await user.click(screen.getAllByText('Meldung löschen')[1]);
  await waitFor(() => expect(callbacks.onDelete).toHaveBeenCalledWith(7));
  expect(remove).toHaveBeenCalledWith(7, 0);
});
