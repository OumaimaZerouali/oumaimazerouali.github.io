function makeFocusable(block) {
    block.tabIndex = 0;
}

function nameCodeExample(block) {
    block.setAttribute('role', 'group');
    block.setAttribute('aria-label', 'Codevoorbeeld');
}

const code = [...document.querySelectorAll('.episode-body pre')];
const tables = [...document.querySelectorAll('.episode-body table')];
[...code, ...tables].forEach(makeFocusable);
code.forEach(nameCodeExample);
