import { test, expect } from '@playwright/test';
import { formatId } from '../src/report.js';
import { randomUUID } from 'node:crypto';
test('load failure, cancelled edit, failed save/delete, stale delete and deleted-elsewhere feedback', async ({
  page,
  request,
}) => {
  const created = await request.post('/api/reports', {
    multipart: {
      report: {
        name: 'r.json',
        mimeType: 'application/json',
        buffer: Buffer.from(
          JSON.stringify({
            clientRequestId: randomUUID(),
            description: 'QA failure paths',
            category: 'DEFECT',
            latitude: 0,
            longitude: 0,
          }),
        ),
      },
    },
  });
  expect(created.status()).toBe(201);
  const report = await created.json(),
    path = '/api/reports/' + report.id;
  try {
    await page.route('**/api/reports', (route) => route.abort());
    await page.goto('/');
    await expect(page.getByRole('alert')).toContainText('Meldungen konnten nicht geladen werden');
    await page.unroute('**/api/reports');
    await page.getByRole('button', { name: 'Erneut laden' }).click();
    await page
      .getByRole('link', { name: new RegExp('Meldung ' + formatId(report.id) + ':') })
      .click();
    await page.getByRole('button', { name: 'Bearbeiten', exact: true }).click();
    await page.getByLabel('Beschreibung', { exact: true }).fill('Should be cancelled');
    await page.getByRole('button', { name: 'Abbrechen', exact: true }).click();
    await expect(page.locator('.detail .description')).toHaveText('QA failure paths');
    await page.getByRole('button', { name: 'Bearbeiten', exact: true }).click();
    await page.getByLabel('Beschreibung', { exact: true }).fill('Keep my draft');
    await page.route('**' + path, (route) =>
      route.request().method() === 'PUT'
        ? route.fulfill({
            status: 503,
            json: {
              code: 'DATABASE_UNAVAILABLE',
              message: 'Dienst nicht erreichbar.',
              fieldErrors: {},
            },
          })
        : route.continue(),
    );
    await page.getByRole('button', { name: 'Speichern', exact: true }).click();
    await expect(page.getByRole('alert')).toContainText('Dienst nicht erreichbar');
    await expect(page.getByLabel('Beschreibung', { exact: true })).toHaveValue('Keep my draft');
    expect((await (await request.get(path)).json()).description).toBe('QA failure paths');
    await page.unroute('**' + path);
    await page.getByRole('button', { name: 'Abbrechen', exact: true }).click();
    await page.route('**' + path + '?version=*', (route) =>
      route.fulfill({
        status: 500,
        json: { code: 'INTERNAL_ERROR', message: 'Aktion nicht bestätigt.', fieldErrors: {} },
      }),
    );
    await page.getByRole('button', { name: 'Meldung löschen', exact: true }).click();
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Meldung löschen', exact: true })
      .click();
    await expect(page.getByRole('alert')).toContainText('Aktion nicht bestätigt');
    expect((await request.get(path)).status()).toBe(200);
    await page.unroute('**' + path + '?version=*');
    await request.put(path, {
      data: {
        description: 'New version',
        category: 'POLLUTION',
        status: 'IN_PROGRESS',
        version: 0,
      },
    });
    await page.getByRole('button', { name: 'Meldung löschen', exact: true }).click();
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Meldung löschen', exact: true })
      .click();
    await expect(page.getByRole('alert')).toContainText('inzwischen geändert');
    expect((await request.get(path)).status()).toBe(200);
    await page.getByRole('button', { name: 'Aktuellen Stand laden' }).click();
    await page.getByRole('button', { name: 'Bearbeiten', exact: true }).click();
    await request.delete(path + '?version=1');
    await page.getByRole('button', { name: 'Speichern', exact: true }).click();
    await expect(page.getByRole('alert')).toContainText('nicht');
    await page.getByRole('button', { name: 'Zur Übersicht', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Meldungsübersicht' })).toBeFocused();
  } finally {
    const current = await request.get(path);
    if (current.ok()) await request.delete(path + '?version=' + (await current.json()).version);
  }
});
