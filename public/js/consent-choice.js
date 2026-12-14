const KEY = 'cookie-consent';

export function savedChoice() {
    try { return localStorage.getItem(KEY); } catch { return null; }
}

export function saveChoice(choice) {
    try { localStorage.setItem(KEY, choice); } catch { /* not kept */ }
}
