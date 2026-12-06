export class ApiError extends Error {
  constructor(message, status = 0, code = 'TRANSPORT_ERROR', fieldErrors = {}) {
    super(message); this.status = status; this.code = code; this.fieldErrors = fieldErrors;
  }
}
export async function request(path, options = {}) {
  let response;
  try {
    response = await fetch('/api' + path, { ...options, headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers } });
  } catch (error) {
    if (error.name === 'AbortError') throw error;
    throw new ApiError('Die Verbindung ist unterbrochen. Der Ausgang der Aktion konnte nicht bestätigt werden. Bitte laden Sie den aktuellen Stand.');
  }
  if (!response.ok) {
    let error = {};
    try { error = await response.json(); } catch { /* generic response below */ }
    throw new ApiError(error.message || 'Die Aktion konnte nicht bestätigt werden. Bitte versuchen Sie es erneut.', response.status, error.code, error.fieldErrors);
  }
  return response.status === 204 ? null : response.json();
}
export const fetchReports = (signal) => request('/reports', { signal });
export const fetchReport = (id, signal) => request('/reports/' + id, { signal });
export const updateReport = (id, values) => request('/reports/' + id, { method: 'PUT', body: JSON.stringify(values) });
export const deleteReport = (id, version) => request('/reports/' + id + '?version=' + version, { method: 'DELETE' });
