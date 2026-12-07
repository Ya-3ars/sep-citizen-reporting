import { useEffect, useRef } from 'react';
export default function ConfirmDialog({ title, children, busy, confirmText, onConfirm, onCancel }) {
  const dialog = useRef(null);
  useEffect(() => {
    const element = dialog.current;
    const previous = document.activeElement;
    element.showModal();
    return () => {
      element.close();
      if (previous?.isConnected) previous.focus();
    };
  }, []);
  return (
    <dialog
      ref={dialog}
      aria-labelledby="confirmation-title"
      onCancel={(event) => {
        event.preventDefault();
        if (!busy) onCancel();
      }}
    >
      <h2 id="confirmation-title">{title}</h2>
      {children}
      <div className="actions">
        <button type="button" className="danger primary" disabled={busy} onClick={onConfirm}>
          {busy ? 'Wird gelöscht …' : confirmText}
        </button>
        <button type="button" className="text-button" disabled={busy} onClick={onCancel} autoFocus>
          Abbrechen
        </button>
      </div>
    </dialog>
  );
}
