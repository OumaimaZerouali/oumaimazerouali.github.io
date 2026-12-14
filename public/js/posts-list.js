const PAGE_SIZE = 7;
const filters = [...document.querySelectorAll('[data-filter]')];
const rows = [...document.querySelectorAll('.row')];
const pager = document.querySelector('.pager');
const chosen = { topic: 'all', page: 1 };

const matchingRows = () =>
    rows.filter(row => chosen.topic === 'all' || row.dataset.topics.split(' ').includes(chosen.topic));

const clamp = (number, min, max) => Math.min(Math.max(min, Math.trunc(number)), max);

function readAddress() {
    const query = new URLSearchParams(location.search);
    const topic = query.get('onderwerp');
    if (filters.some(filter => filter.dataset.filter === topic)) chosen.topic = topic;
    chosen.page = Number(query.get('pagina')) || 1;
}

function writeAddress() {
    const query = new URLSearchParams();
    if (chosen.topic !== 'all') query.set('onderwerp', chosen.topic);
    if (chosen.page > 1) query.set('pagina', chosen.page);
    history.replaceState(null, '', query.size ? `?${query}` : location.pathname);
}

function showRows(matches) {
    const start = (chosen.page - 1) * PAGE_SIZE;
    const visible = matches.slice(start, start + PAGE_SIZE);
    rows.forEach(row => row.hidden = !visible.includes(row));
}

function markChosenFilter() {
    filters.forEach(filter => filter.setAttribute('aria-pressed', String(filter.dataset.filter === chosen.topic)));
}

function pageButton(number) {
    const button = document.createElement('button');
    button.type = 'button';
    button.textContent = number;
    button.setAttribute('aria-label', `Pagina ${number}`);
    if (number === chosen.page) button.setAttribute('aria-current', 'page');
    button.addEventListener('click', () => turnTo(number));
    return button;
}

function showPager(pages) {
    pager.hidden = pages === 1;
    pager.replaceChildren(...Array.from({ length: pages }, (_, index) => pageButton(index + 1)));
}

function announce(posts, pages) {
    document.getElementById('filter-status').textContent = `${posts} posts, pagina ${chosen.page} van ${pages}`;
}

function show() {
    const matches = matchingRows();
    const pages = Math.max(1, Math.ceil(matches.length / PAGE_SIZE));
    chosen.page = clamp(chosen.page, 1, pages);
    showRows(matches);
    markChosenFilter();
    showPager(pages);
    announce(matches.length, pages);
    writeAddress();
}

function turnTo(page) {
    chosen.page = page;
    show();
    pager.querySelector('[aria-current]').focus({ preventScroll: true });
    document.getElementById('contents-title').scrollIntoView();
}

function choose(topic) {
    chosen.topic = topic;
    chosen.page = 1;
    show();
}

if (pager) {
    filters.forEach(filter => filter.addEventListener('click', () => choose(filter.dataset.filter)));
    readAddress();
    show();
}
