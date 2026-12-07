export const categories = {
  DEFECT: 'Defekt',
  DAMAGE: 'Schaden',
  POLLUTION: 'Verunreinigung',
  PARKING: 'Parkverstoß',
};
export const formatId = (id) => String(id).padStart(6, '0');
export const statuses = { OPEN: 'Offen', IN_PROGRESS: 'In Bearbeitung', RESOLVED: 'Erledigt' };
export const formatDate = (value) =>
  new Intl.DateTimeFormat('de-DE', { dateStyle: 'medium', timeStyle: 'short' }).format(
    new Date(value),
  );
// Java strip deliberately includes control whitespace; match the server exactly.
export const strip = (text) =>
  text.replace(
    // oxlint-disable-next-line no-control-regex
    /^[\u0009-\u000D\u001C-\u0020\u1680\u2000-\u2006\u2008-\u200A\u2028\u2029\u205F\u3000]+|[\u0009-\u000D\u001C-\u0020\u1680\u2000-\u2006\u2008-\u200A\u2028\u2029\u205F\u3000]+$/g,
    '',
  );
export function validateDescription(text) {
  const value = strip(text);
  if (!value) return 'Bitte geben Sie eine Beschreibung ein.';
  if (value.length > 2000) return 'Die Beschreibung darf höchstens 2000 Zeichen lang sein.';
  if (value.includes('\0') || !value.isWellFormed())
    return 'Die Beschreibung enthält ungültige Zeichen.';
  return '';
}
