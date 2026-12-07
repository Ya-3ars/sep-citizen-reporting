import { test, expect } from '@playwright/test';
import { formatId } from '../src/report.js';
import { randomUUID } from 'node:crypto';
const photo = Buffer.from(
  'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jRZkAAAAASUVORK5CYII=',
  'base64',
);
test('staff lifecycle, stale edits, literal text, keyboard dialog and responsive layout', async ({
  page,
  request,
}, testInfo) => {
  const ids = [];
  async function create(description, withPhoto) {
    const multipart = {
      report: {
        name: 'report.json',
        mimeType: 'application/json',
        buffer: Buffer.from(
          JSON.stringify({
            clientRequestId: randomUUID(),
            description,
            category: 'DEFECT',
            latitude: 49.4774,
            longitude: 8.4452,
          }),
        ),
      },
    };
    if (withPhoto) multipart.photo = { name: 'test.png', mimeType: 'image/png', buffer: photo };
    const response = await request.post('/api/reports', { multipart });
    expect(response.status()).toBe(201);
    const report = await response.json();
    ids.push(report.id);
    return report;
  }
  try {
    const first = await create(
      'Defekte Straßenbeleuchtung am Berliner Platz. Die Laterne neben der Haltestelle bleibt auch abends dunkel.',
      true,
    );
    const second = await create(
      'Verunreinigung auf dem Gehweg. <script>window.unwanted=true</script> Bitte die Glasscherben entfernen.',
      false,
    );
    await page.goto('/');
    await expect(page.getByRole('heading', { name: 'Meldungsübersicht' })).toBeVisible();
    await page
      .getByRole('link', { name: new RegExp('Meldung ' + formatId(first.id) + ':') })
      .click();
    await expect(
      page.getByRole('heading', { name: 'Meldung ' + formatId(first.id), exact: true }),
    ).toBeFocused();
    await expect(page.getByAltText('Foto zur Meldung')).toBeVisible();
    await expect(page.locator('.leaflet-tile-loaded').first()).toBeVisible({ timeout: 15000 });
    await expect(page.locator('.edited-at')).toHaveText('bearbeitet: original');
    await page.locator('.detail').screenshot({ path: testInfo.outputPath('after-web-detail.png') });
    const actionBefore = await page
      .getByRole('button', { name: 'Bearbeiten', exact: true })
      .boundingBox();
    await page.getByRole('button', { name: 'Bearbeiten', exact: true }).click();
    const actionEditing = await page
      .getByRole('button', { name: 'Speichern', exact: true })
      .boundingBox();
    expect(actionEditing).toEqual(actionBefore);
    await page.locator('.detail').screenshot({ path: testInfo.outputPath('after-web-edit.png') });
    await page.getByLabel('Beschreibung', { exact: true }).fill('');
    await page.getByRole('button', { name: 'Speichern', exact: true }).click();
    await expect(page.getByText('Bitte geben Sie eine Beschreibung ein.')).toBeVisible();
    await page
      .getByLabel('Beschreibung', { exact: true })
      .fill('Laterne an der Haltestelle ausgefallen.');
    await page.getByLabel('Kategorie', { exact: true }).selectOption('POLLUTION');
    await page.getByLabel('Status', { exact: true }).selectOption('IN_PROGRESS');
    await page.getByRole('button', { name: 'Speichern', exact: true }).click();
    await expect(page.getByRole('status')).toHaveText('Änderungen gespeichert.');
    await expect(page.locator('.edited-at time')).toBeVisible();
    const editedAt = await page.locator('.edited-at').innerText();
    await page.locator('.detail').screenshot({ path: testInfo.outputPath('after-web-saved.png') });
    await page
      .getByRole('link', { name: new RegExp('Meldung ' + formatId(second.id) + ':') })
      .click();
    await expect(page.locator('.edited-at')).toHaveText('bearbeitet: original');
    await page
      .getByRole('link', { name: new RegExp('Meldung ' + formatId(first.id) + ':') })
      .click();
    await expect(page.locator('.edited-at')).toHaveText(editedAt);
    await page.reload();
    await page
      .getByRole('link', { name: new RegExp('Meldung ' + formatId(first.id) + ':') })
      .click();
    await expect(page.locator('.edited-at')).toHaveText(editedAt);
    let current = await (await request.get('/api/reports/' + first.id)).json();
    expect(current.category).toBe('POLLUTION');
    expect(current.version).toBe(1);
    await page.getByRole('button', { name: 'Bearbeiten', exact: true }).click();
    await page.getByLabel('Beschreibung', { exact: true }).fill('Mein ungespeicherter Entwurf');
    await request.put('/api/reports/' + first.id, {
      data: {
        description: 'Änderung eines anderen Mitarbeiters',
        category: 'DEFECT',
        status: 'RESOLVED',
        version: 1,
      },
    });
    await page.getByRole('button', { name: 'Speichern', exact: true }).click();
    await expect(page.getByText(/Ihre Eingaben bleiben/)).toBeVisible();
    await expect(page.getByLabel('Beschreibung', { exact: true })).toHaveValue(
      'Mein ungespeicherter Entwurf',
    );
    page.once('dialog', (dialog) => dialog.accept());
    await page.getByRole('button', { name: 'Aktuellen Stand laden' }).click();
    await expect(page.getByRole('status')).toHaveText('Aktueller Stand geladen.');
    await page.getByRole('button', { name: 'Meldung löschen', exact: true }).click();
    await page
      .getByRole('dialog')
      .screenshot({ path: testInfo.outputPath('after-web-delete.png') });
    await page.keyboard.press('Escape');
    await expect(page.getByRole('dialog')).not.toBeVisible();
    await expect(page.getByRole('button', { name: 'Meldung löschen', exact: true })).toBeFocused();
    await page.getByRole('button', { name: 'Meldung löschen', exact: true }).click();
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Meldung löschen', exact: true })
      .click();
    await expect(page.getByRole('heading', { name: 'Meldungsübersicht' })).toBeFocused();
    expect((await request.get('/api/reports/' + first.id + '/photo')).status()).toBe(404);
    await page.setViewportSize({ width: 390, height: 844 });
    await page
      .getByRole('link', { name: new RegExp('Meldung ' + formatId(second.id) + ':') })
      .click();
    await expect(page.locator('.description')).toContainText(
      '<script>window.unwanted=true</script>',
    );
    expect(await page.evaluate(() => window.unwanted)).toBeUndefined();
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(
      true,
    );
    await page.screenshot({ path: testInfo.outputPath('after-web-narrow.png'), fullPage: true });
    await page.setViewportSize({ width: 1440, height: 2200 });
    await page.evaluate(() => {
      document.documentElement.style.zoom = '2';
    });
    await expect(page.locator('.overview')).not.toBeVisible();
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(
      true,
    );
    await page.screenshot({
      path: testInfo.outputPath('after-web-200percent.png'),
      fullPage: false,
    });
  } finally {
    for (const id of ids) {
      const response = await request.get('/api/reports/' + id);
      if (response.ok()) {
        const report = await response.json();
        await request.delete('/api/reports/' + id + '?version=' + report.version);
      }
    }
  }
});
