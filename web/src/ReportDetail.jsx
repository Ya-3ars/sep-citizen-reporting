import { useEffect, useRef, useState } from 'react';
import { fetchReport, updateReport, deleteReport } from './api';
import { categories, statuses, formatDate, formatId, strip, validateDescription } from './report';
import ReportMap from './ReportMap';
import ConfirmDialog from './ConfirmDialog';
export default function ReportDetail({ initial, onChange, onDelete, onClose, onEditing }) {
  const [report, setReport] = useState(initial);
  const [draft, setDraft] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState('');
  const [confirm, setConfirm] = useState(false);
  const [photoFailed, setPhotoFailed] = useState(false);
  const isEditing = draft !== null;
  const title = useRef(null),
    editButton = useRef(null),
    textField = useRef(null);
  useEffect(() => {
    title.current.focus();
  }, []);
  useEffect(() => {
    if (!isEditing) return;
    textField.current?.focus();
    const warn = (event) => {
      event.preventDefault();
      event.returnValue = '';
    };
    window.addEventListener('beforeunload', warn);
    return () => window.removeEventListener('beforeunload', warn);
  }, [isEditing]);
  function edit() {
    setDraft({
      description: report.description,
      category: report.category,
      status: report.status,
      version: report.version,
    });
    setError(null);
    setNotice('');
    onEditing(true);
  }
  function finishEditing() {
    setDraft(null);
    onEditing(false);
  }
  async function save(event) {
    event.preventDefault();
    const invalid = validateDescription(draft.description);
    if (invalid) {
      setError({
        message: 'Bitte prüfen Sie Ihre Angaben.',
        fieldErrors: { description: invalid },
      });
      textField.current.focus();
      return;
    }
    setBusy(true);
    setError(null);
    setNotice('');
    try {
      const updated = await updateReport(report.id, {
        ...draft,
        description: strip(draft.description),
      });
      setReport(updated);
      onChange(updated);
      finishEditing();
      setNotice('Änderungen gespeichert.');
      queueMicrotask(() => editButton.current?.focus());
    } catch (failure) {
      setError(failure);
    } finally {
      setBusy(false);
    }
  }
  async function reload() {
    if (
      draft &&
      !window.confirm('Ungespeicherte Änderungen verwerfen und den aktuellen Stand laden?')
    )
      return;
    setBusy(true);
    setError(null);
    try {
      const current = await fetchReport(report.id);
      setReport(current);
      onChange(current);
      finishEditing();
      setNotice('Aktueller Stand geladen.');
    } catch (failure) {
      setError(failure);
    } finally {
      setBusy(false);
    }
  }
  async function remove() {
    setBusy(true);
    setError(null);
    try {
      await deleteReport(report.id, report.version);
      onDelete(report.id);
    } catch (failure) {
      setConfirm(false);
      setError(failure);
    } finally {
      setBusy(false);
    }
  }
  const fieldError = error?.fieldErrors?.description;
  return (
    <section className="detail" aria-labelledby="detail-title" aria-busy={busy}>
      <button className="text-button back" disabled={busy || !!draft} onClick={onClose}>
        Zurück zur Übersicht
      </button>
      <h2 id="detail-title" tabIndex="-1" ref={title}>
        Meldung {formatId(report.id)}
      </h2>
      <div className="report-summary">
        <p>{categories[report.category]}</p>
        <p>{statuses[report.status]}</p>
      </div>
      <div className="report-dates metadata">
        <p>{formatDate(report.createdAt)}</p>
        <p className="edited-at">
          bearbeitet:{' '}
          {report.version === 0 ? (
            'original'
          ) : (
            <time dateTime={report.updatedAt}>{formatDate(report.updatedAt)}</time>
          )}
        </p>
      </div>
      <div className="actions detail-actions">
        {draft ? (
          <>
            <button key="save" type="submit" form="edit-report" className="primary" disabled={busy}>
              {busy ? 'Speichern …' : 'Speichern'}
            </button>
            <button
              key="cancel"
              type="button"
              className="text-button"
              disabled={busy}
              onClick={() => {
                finishEditing();
                setError(null);
                queueMicrotask(() => editButton.current?.focus());
              }}
            >
              Abbrechen
            </button>
          </>
        ) : (
          <>
            <button
              key="edit"
              type="button"
              className="primary"
              ref={editButton}
              disabled={busy}
              onClick={edit}
            >
              Bearbeiten
            </button>
            <button
              key="delete"
              type="button"
              className="text-button danger"
              disabled={busy}
              onClick={() => {
                setError(null);
                setConfirm(true);
              }}
            >
              Meldung löschen
            </button>
          </>
        )}
      </div>
      {error && (
        <div className="error" role="alert">
          <p>
            <strong>Aktion nicht bestätigt</strong>
            <br />
            {error.message}
          </p>
          {error.code === 'VERSION_CONFLICT' && (
            <p>Die Meldung wurde inzwischen geändert. Ihre Eingaben bleiben hier erhalten.</p>
          )}
          {error.status === 404 ? (
            <button
              className="text-button"
              onClick={() => {
                finishEditing();
                onDelete(report.id);
              }}
            >
              Zur Übersicht
            </button>
          ) : (
            <button className="text-button" disabled={busy} onClick={reload}>
              Aktuellen Stand laden
            </button>
          )}
        </div>
      )}
      <p className="visually-hidden" role="status">
        {notice}
      </p>
      {draft ? (
        <form id="edit-report" onSubmit={save} noValidate>
          <label htmlFor="edit-category">Kategorie</label>
          <select
            id="edit-category"
            required
            disabled={busy}
            value={draft.category}
            onChange={(event) => setDraft({ ...draft, category: event.target.value })}
          >
            {Object.entries(categories).map(([key, label]) => (
              <option key={key} value={key}>
                {label}
              </option>
            ))}
          </select>
          <label htmlFor="edit-description">Beschreibung</label>
          <textarea
            id="edit-description"
            ref={textField}
            required
            rows="6"
            disabled={busy}
            value={draft.description}
            aria-invalid={!!fieldError}
            aria-describedby={fieldError ? 'description-error' : undefined}
            onChange={(event) => setDraft({ ...draft, description: event.target.value })}
          />
          {fieldError && (
            <p id="description-error" className="error">
              {fieldError}
            </p>
          )}
          <label htmlFor="edit-status">Status</label>
          <select
            id="edit-status"
            required
            disabled={busy}
            value={draft.status}
            onChange={(event) => setDraft({ ...draft, status: event.target.value })}
          >
            {Object.entries(statuses).map(([key, label]) => (
              <option key={key} value={key}>
                {label}
              </option>
            ))}
          </select>
        </form>
      ) : (
        <>
          <h3>Beschreibung</h3>
          <p className="description">{report.description}</p>
        </>
      )}
      <h3>Ort</h3>
      <div className="media-frame">
        <ReportMap latitude={report.latitude} longitude={report.longitude} />
        <p className="metadata coordinates">
          {report.latitude.toFixed(6)}, {report.longitude.toFixed(6)}
        </p>
      </div>
      {report.photoUrl && (
        <>
          <h3>Foto</h3>
          {photoFailed ? (
            <p className="error" role="status">
              Das Foto konnte nicht geladen werden.{' '}
              <button className="text-button" onClick={() => setPhotoFailed(false)}>
                Erneut laden
              </button>
            </p>
          ) : (
            <a
              className="media-frame photo-frame"
              href={report.photoUrl}
              target="_blank"
              rel="noreferrer"
              aria-label="Foto in voller Größe öffnen"
            >
              <img
                className="report-photo"
                src={report.photoUrl}
                alt="Foto zur Meldung"
                onError={() => setPhotoFailed(true)}
              />
            </a>
          )}
        </>
      )}
      {confirm && (
        <ConfirmDialog
          title={'Meldung ' + formatId(report.id) + ' löschen?'}
          busy={busy}
          confirmText="Meldung löschen"
          onConfirm={remove}
          onCancel={() => setConfirm(false)}
        >
          <p>Die Meldung und ihr Foto werden dauerhaft gelöscht.</p>
          <p className="description">{report.description.slice(0, 180)}</p>
        </ConfirmDialog>
      )}
    </section>
  );
}
