const MINIMUM_HEADINGS = 3;
const toc = document.querySelector('.toc');
const headings = [...document.querySelectorAll('.episode-body h1, .episode-body h2')];

function entryFor(heading, index) {
    heading.id = heading.id || `deel-${index + 1}`;
    const link = document.createElement('a');
    link.href = `#${heading.id}`;
    link.textContent = heading.textContent.trim();
    const item = document.createElement('li');
    item.append(link);
    return item;
}

if (toc && headings.length >= MINIMUM_HEADINGS) {
    toc.querySelector('ul').append(...headings.map(entryFor));
    toc.open = window.matchMedia('(min-width: 1001px)').matches;
    toc.hidden = false;
}
