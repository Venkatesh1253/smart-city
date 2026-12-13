/* Smart City Madanapalli: shared behaviour for every page */

// Navigation: solid background once scrolled, mobile menu toggle
(function () {
    const nav = document.getElementById('siteNav');
    if (!nav) return;

    // Pages without a dark banner at the top keep the nav solid all the time
    const alwaysSolid = nav.hasAttribute('data-solid');
    const onScroll = () => nav.classList.toggle('scrolled', alwaysSolid || window.scrollY > 40);
    window.addEventListener('scroll', onScroll);
    onScroll();

    const toggle = document.getElementById('navToggle');
    const links = document.getElementById('navLinks');
    if (toggle && links) {
        toggle.addEventListener('click', () => {
            const open = links.classList.toggle('open');
            toggle.setAttribute('aria-expanded', open);
            nav.classList.add('scrolled');
        });
        links.querySelectorAll('a').forEach(a => a.addEventListener('click', () => {
            links.classList.remove('open');
            toggle.setAttribute('aria-expanded', 'false');
        }));
    }
})();

// Logged-in user's name in the nav ("Hi, Ravi")
(function () {
    const slot = document.getElementById('navUser');
    if (!slot) return;
    fetch('me', { credentials: 'same-origin' })
        .then(r => r.json())
        .then(me => {
            if (me.loggedIn) {
                slot.textContent = 'Hi, ' + me.name.split(' ')[0];
                slot.hidden = false;
            }
        })
        .catch(() => { /* greeting is optional */ });
})();

// Home hero: fade the video in only once it plays (the fallback image shows until then)
(function () {
    const video = document.querySelector('.hero-video');
    if (!video) return;
    const show = () => video.classList.add('playing');
    video.addEventListener('playing', show);
    if (!video.paused && video.readyState > 2) show();
})();

/**
 * Render a list of places (schools, colleges, hospitals) into a container.
 * Each item: { id, name, tag, images[], rating, text, location, timings, url, linkLabel, contain[] }
 * contain: image files that are logos and must be shown whole instead of cropped.
 */
function renderListing(containerId, items) {
    const container = document.getElementById(containerId);
    if (!container) return;

    const stars = (rating) => {
        let html = '';
        for (let i = 1; i <= 5; i++) {
            if (rating >= i) html += '<i class="fa-solid fa-star"></i>';
            else if (rating >= i - 0.5) html += '<i class="fa-solid fa-star-half-stroke"></i>';
            else html += '<i class="fa-regular fa-star"></i>';
        }
        return html + `<span>${rating.toFixed(1)}</span>`;
    };

    const fit = (item, src) => (item.contain || []).includes(src) ? ' class="contain"' : '';

    const media = (item) => {
        const carouselId = `carousel-${item.id}`;   // unique per item so every carousel works
        if (item.images.length === 1) {
            return `<img src="${item.images[0]}"${fit(item, item.images[0])} alt="${item.name}" loading="lazy">`;
        }
        const indicators = item.images.map((_, i) =>
            `<button type="button" data-bs-target="#${carouselId}" data-bs-slide-to="${i}"
                     ${i === 0 ? 'class="active" aria-current="true"' : ''} aria-label="Photo ${i + 1}"></button>`).join('');
        const slides = item.images.map((src, i) =>
            `<div class="carousel-item ${i === 0 ? 'active' : ''}">
                 <img src="${src}"${fit(item, src)} alt="${item.name} photo ${i + 1}" loading="lazy">
             </div>`).join('');
        return `
            <div id="${carouselId}" class="carousel slide" data-bs-ride="false">
                <div class="carousel-indicators">${indicators}</div>
                <div class="carousel-inner">${slides}</div>
                <button class="carousel-control-prev" type="button" data-bs-target="#${carouselId}" data-bs-slide="prev">
                    <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                    <span class="visually-hidden">Previous</span>
                </button>
                <button class="carousel-control-next" type="button" data-bs-target="#${carouselId}" data-bs-slide="next">
                    <span class="carousel-control-next-icon" aria-hidden="true"></span>
                    <span class="visually-hidden">Next</span>
                </button>
            </div>`;
    };

    container.innerHTML = items.map(item => `
        <article class="listing-item" id="${item.id}">
            <div class="listing-media">
                ${item.tag ? `<span class="listing-tag">${item.tag}</span>` : ''}
                ${media(item)}
            </div>
            <div class="listing-body">
                <h3>${item.name}</h3>
                <div class="rating" aria-label="Rated ${item.rating} out of 5">${stars(item.rating)}</div>
                <p>${item.text}</p>
                <ul class="meta">
                    <li><i class="fa-solid fa-location-dot"></i><span>${item.location}</span></li>
                    <li><i class="fa-regular fa-clock"></i><span>${item.timings}</span></li>
                </ul>
                <a href="${item.url}" class="btn-main btn-sm" target="_blank" rel="noopener">
                    ${item.linkLabel || 'Learn more'} <i class="fa-solid fa-arrow-up-right-from-square"></i>
                </a>
            </div>
        </article>`).join('');
}
