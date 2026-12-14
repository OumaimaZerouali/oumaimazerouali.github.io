const SETTINGS = {
    repo: 'OumaimaZerouali/oumaimazerouali.github.io', 'repo-id': 'R_kgDOLl6lYA',
    category: 'General', 'category-id': 'DIC_kwDOLl6lYM4C1TO3', mapping: 'pathname', strict: '0',
    'reactions-enabled': '1', 'emit-metadata': '0', 'input-position': 'bottom', theme: 'light', lang: 'nl',
};
const button = document.querySelector('.show-comments');
const note = document.querySelector('.comments-note');

function commentsScript() {
    const script = document.createElement('script');
    Object.entries(SETTINGS).forEach(([key, value]) => script.setAttribute(`data-${key}`, value));
    script.src = 'https://giscus.app/client.js';
    script.crossOrigin = 'anonymous';
    script.async = true;
    return script;
}

function reportFailure(script) {
    script.remove();
    note.textContent = 'De reacties zijn nu niet bereikbaar. Probeer het later opnieuw.';
    note.hidden = false;
    button.hidden = false;
}

function loadComments() {
    const script = commentsScript();
    script.addEventListener('error', () => reportFailure(script));
    note.hidden = true;
    button.hidden = true;
    document.querySelector('.giscus-wrapper').append(script);
}

if (button) {
    button.hidden = false;
    button.addEventListener('click', loadComments);
}
