const REQUEST_TIMEOUT_MS = 25_000;
const UNCONFIRMED =
  'Der Ausgang der Aktion konnte nicht bestätigt werden. Bitte laden Sie den aktuellen Stand.';

export class ApiError extends Error {
  constructor(message, status = 0, code = 'TRANSPORT_ERROR', fieldErrors = {}) {
    super(message);
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
  }
}

export async function request(path, options = {}) {
  const controller = new AbortController();
  const cancel = () => controller.abort();
  const externalSignal = options.signal;
  if (externalSignal?.aborted) cancel();
  else externalSignal?.addEventListener('abort', cancel, { once: true });
  let timedOut = false;
  const timer = setTimeout(() => {
    timedOut = true;
    controller.abort();
  }, REQUEST_TIMEOUT_MS);

  try {
    const response = await fetch('/api' + path, {
      ...options,
      signal: controller.signal,
      headers: {
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...options.headers,
      },
    });
    if (!response.ok) {
      let error = {};
      try {
        error = (await response.json()) || {};
      } catch {
        /* Use the generic HTTP message below. */
      }
      throw new ApiError(
        error.message || 'Die Aktion konnte nicht bestätigt werden. Bitte versuchen Sie es erneut.',
        response.status,
        error.code,
        error.fieldErrors,
      );
    }
    if (response.status === 204) return null;
    try {
      return await response.json();
    } catch {
      throw new ApiError(
        'Die Serverantwort konnte nicht gelesen werden. ' + UNCONFIRMED,
        0,
        'INVALID_RESPONSE',
      );
    }
  } catch (error) {
    // Cancelling a request cannot establish whether a write committed on the server.
    if (externalSignal?.aborted) throw new DOMException('Aborted', 'AbortError');
    if (timedOut)
      throw new ApiError('Die Anfrage hat zu lange gedauert. ' + UNCONFIRMED, 0, 'REQUEST_TIMEOUT');
    if (error instanceof ApiError) throw error;
    throw new ApiError('Die Verbindung ist unterbrochen. ' + UNCONFIRMED);
  } finally {
    clearTimeout(timer);
    externalSignal?.removeEventListener('abort', cancel);
  }
}

export const fetchReports = (signal) => request('/reports', { signal });
export const fetchReport = (id, signal) => request('/reports/' + id, { signal });
export const updateReport = (id, values) =>
  request('/reports/' + id, { method: 'PUT', body: JSON.stringify(values) });
export const deleteReport = (id, version) =>
  request('/reports/' + id + '?version=' + version, { method: 'DELETE' });
