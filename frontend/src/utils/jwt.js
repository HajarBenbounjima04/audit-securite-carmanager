export function decodeJwt(token) {
  try {
    const raw = token.replace(/^Bearer\s+/i, '');
    const payload = raw.split('.')[1];
    const padded = payload + '='.repeat((4 - (payload.length % 4)) % 4);
    const json = atob(padded.replace(/-/g, '+').replace(/_/g, '/'));
    return JSON.parse(json);
  } catch (e) {
    return null;
  }
}
