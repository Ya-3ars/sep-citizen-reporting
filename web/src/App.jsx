import { useEffect, useRef, useState } from 'react';
import { fetchReport, fetchReports } from './api';
import { categories, statuses, formatDate, formatId } from './report';
import ReportDetail from './ReportDetail';
import './App.css';
export default function App() {
  const [reports, setReports] = useState([]),
    [selected, setSelected] = useState(null);
  const [loading, setLoading] = useState(true),
    [opening, setOpening] = useState(false);
  const [error, setError] = useState(null),
    [editing, setEditing] = useState(false),
    [notice, setNotice] = useState('');
  const heading = useRef(null),
    readSequence = useRef(0);
  useEffect(() => {
    document.documentElement.lang = 'de';
    document.title = 'City Reports – Meldungsübersicht';
    const controller = new AbortController();
    fetchReports(controller.signal)
      .then(setReports)
      .catch((failure) => {
        if (failure.name !== 'AbortError') setError(failure);
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, []);
  async function refresh() {
    setLoading(true);
    setError(null);
    setNotice('');
    try {
      setReports(await fetchReports());
    } catch (failure) {
      setError(failure);
    } finally {
      setLoading(false);
    }
  }
  async function open(id) {
    if (editing) return;
    const sequence = ++readSequence.current;
    setOpening(true);
    setError(null);
    setSelected(null);
    setNotice('');
    try {
      const report = await fetchReport(id);
      if (sequence === readSequence.current) setSelected(report);
    } catch (failure) {
      if (sequence === readSequence.current) setError(failure);
    } finally {
      if (sequence === readSequence.current) setOpening(false);
    }
  }
  function close() {
    readSequence.current++;
    setSelected(null);
    setOpening(false);
    setEditing(false);
    requestAnimationFrame(() => heading.current?.focus());
  }
  function removed(id) {
    setReports((previous) => previous.filter((report) => report.id !== id));
    close();
    setNotice('Die Meldung ist nicht mehr in der Übersicht vorhanden.');
  }
  return (
    <div className="page">
      <header>City Reports</header>
      <main>
        <h1 ref={heading} tabIndex="-1">
          Meldungsübersicht
        </h1>
        {notice && <p role="status">{notice}</p>}
        {error && (
          <div role="alert" className="error">
            <p>
              <strong>Meldungen konnten nicht geladen werden.</strong>
              <br />
              {error.message}
            </p>
            <button onClick={refresh} disabled={loading}>
              Erneut laden
            </button>
          </div>
        )}
        <div className={'workspace' + (selected || opening ? ' has-detail' : '')}>
          <section className="overview" aria-label="Meldungen" aria-busy={loading}>
            <button
              className="text-button refresh"
              disabled={loading || editing || opening}
              onClick={refresh}
            >
              Aktualisieren
            </button>
            {editing && (
              <p className="metadata">
                Beenden Sie die Bearbeitung, um eine andere Meldung zu öffnen.
              </p>
            )}
            {loading ? (
              <p role="status">Meldungen werden geladen …</p>
            ) : reports.length === 0 ? (
              <p>Noch keine Meldungen vorhanden.</p>
            ) : (
              <table>
                <caption className="visually-hidden">
                  Eingegangene Meldungen, neueste zuerst
                </caption>
                <thead>
                  <tr>
                    <th>Meldung</th>
                    <th>Status</th>
                    <th>Eingang</th>
                    <th>Kategorie</th>
                  </tr>
                </thead>
                <tbody>
                  {reports.map((report) => (
                    <tr key={report.id} className={selected?.id === report.id ? 'selected' : ''}>
                      <td>
                        <a
                          href={'#report-' + report.id}
                          aria-current={selected?.id === report.id ? 'true' : undefined}
                          aria-disabled={editing}
                          onClick={(event) => {
                            event.preventDefault();
                            open(report.id);
                          }}
                        >
                          <span className="report-number">Meldung {formatId(report.id)}: </span>
                          {report.description.length > 95
                            ? report.description.slice(0, 95) + '…'
                            : report.description}
                        </a>
                      </td>
                      <td data-label="Status">{statuses[report.status]}</td>
                      <td data-label="Eingang">{formatDate(report.createdAt)}</td>
                      <td data-label="Kategorie">{categories[report.category]}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </section>
          {opening && (
            <p className="detail" role="status">
              Meldung wird geladen …
            </p>
          )}
          {selected && (
            <ReportDetail
              key={selected.id}
              initial={selected}
              onEditing={setEditing}
              onClose={close}
              onDelete={removed}
              onChange={(updated) =>
                setReports((previous) =>
                  previous.map((report) => (report.id === updated.id ? updated : report)),
                )
              }
            />
          )}
        </div>
      </main>
    </div>
  );
}
