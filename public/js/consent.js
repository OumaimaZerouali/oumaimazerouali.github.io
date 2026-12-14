import { loadAnalytics } from './analytics.js';
import { savedChoice, saveChoice } from './consent-choice.js';

const banner = document.getElementById('cookie-banner');
const settings = document.getElementById('cookie-settings');
const accept = document.getElementById('accept-cookies');
const decline = document.getElementById('decline-cookies');
let openedByReader = false;

function reserveRoomForBanner() {
    const room = banner.hidden ? '' : `${banner.offsetHeight}px`;
    document.documentElement.style.scrollPaddingBottom = room;
    document.body.style.paddingBottom = room;
}

function reopen() {
    openedByReader = true;
    banner.hidden = false;
    accept.focus();
}

function close() {
    banner.hidden = true;
    if (openedByReader) settings.focus();
    openedByReader = false;
}

function choose(choice) {
    saveChoice(choice);
    close();
    if (choice === 'accepted') loadAnalytics();
}

new ResizeObserver(reserveRoomForBanner).observe(banner);
accept.addEventListener('click', () => choose('accepted'));
decline.addEventListener('click', () => choose('declined'));
settings.addEventListener('click', reopen);

if (savedChoice() === 'accepted') loadAnalytics();
else if (savedChoice() !== 'declined') banner.hidden = false;
