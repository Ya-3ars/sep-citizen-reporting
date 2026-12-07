import { afterEach, expect, test, vi } from 'vitest';
import { request } from './api';

afterEach(() => {
  vi.useRealTimers();
  vi.unstubAllGlobals();
});

function stalledFetch() {
  vi.stubGlobal(
    'fetch',
    vi.fn(
      (_url, { signal }) =>
        new Promise((_resolve, reject) => {
          signal?.addEventListener(
            'abort',
            () => reject(new DOMException('Aborted', 'AbortError')),
            { once: true },
          );
        }),
    ),
  );
}

test('a stalled request eventually releases the UI with an uncertain-outcome message', async () => {
  vi.useFakeTimers();
  stalledFetch();
  let settled = false;
  let failure;
  const result = request('/reports/7', { method: 'PUT', body: '{}' }).then(
    () => {
      settled = true;
    },
    (error) => {
      settled = true;
      failure = error;
    },
  );
  await vi.advanceTimersByTimeAsync(25_000);
  expect(settled).toBe(true);
  await result;
  expect(failure).toMatchObject({
    code: 'REQUEST_TIMEOUT',
    message: expect.stringContaining('nicht bestätigt'),
  });
  expect(vi.getTimerCount()).toBe(0);
});

test('caller cancellation remains an AbortError rather than a displayed connection failure', async () => {
  stalledFetch();
  const controller = new AbortController();
  const result = request('/reports', { signal: controller.signal });
  controller.abort();
  await expect(result).rejects.toMatchObject({ name: 'AbortError' });
});

test('an unreadable success response is reported without leaking parser details or claiming rollback', async () => {
  vi.stubGlobal(
    'fetch',
    vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => {
        throw new SyntaxError('Unexpected token in response');
      },
    }),
  );
  await expect(request('/reports/7', { method: 'PUT', body: '{}' })).rejects.toMatchObject({
    code: 'INVALID_RESPONSE',
    message: expect.stringContaining('nicht bestätigt'),
  });
});

test('a structured server conflict keeps its code, status and field errors', async () => {
  vi.stubGlobal(
    'fetch',
    vi.fn().mockResolvedValue({
      ok: false,
      status: 409,
      json: async () => ({
        code: 'VERSION_CONFLICT',
        message: 'Inzwischen geändert.',
        fieldErrors: {},
      }),
    }),
  );
  await expect(request('/reports/7', { method: 'PUT', body: '{}' })).rejects.toMatchObject({
    code: 'VERSION_CONFLICT',
    status: 409,
    message: 'Inzwischen geändert.',
  });
});
