const $ = (sel) => document.querySelector(sel);

const grid = $('#grid');
const emptyMsg = $('#empty');
const searchEl = $('#search');
const genreEl = $('#genre');
const sortEl = $('#sort');
const movieDialog = $('#movieDialog');
const addDialog = $('#addDialog');

let currentMovieId = null;
let currentScore = 0;

function esc(str) {
  return String(str ?? '').replace(/[&<>"']/g, (c) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
  }[c]));
}

async function api(url, options) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || 'Ошибка запроса');
  return data;
}

function pluralize(n, one, few, many) {
  const m10 = n % 10, m100 = n % 100;
  if (m10 === 1 && m100 !== 11) return one;
  if (m10 >= 2 && m10 <= 4 && (m100 < 10 || m100 >= 20)) return few;
  return many;
}

function posterHtml(m) {
  return m.poster_url
    ? `<img src="${esc(m.poster_url)}" alt="" loading="lazy" onerror="this.replaceWith(document.createTextNode('🎞️'))" />`
    : '🎞️';
}

// ---------- Список ----------
async function loadMovies() {
  const params = new URLSearchParams({
    search: searchEl.value,
    genre: genreEl.value,
    sort: sortEl.value,
  });
  const movies = await api('/api/movies?' + params);
  grid.innerHTML = movies
    .map(
      (m) => `
      <article class="card" data-id="${m.id}">
        <div class="poster">
          ${posterHtml(m)}
          ${m.avg_rating ? `<span class="badge">★ ${m.avg_rating}</span>` : ''}
        </div>
        <div class="card-body">
          <h3 class="card-title">${esc(m.title)}</h3>
          <p class="meta">${[m.year, m.genre].filter(Boolean).map(esc).join(' · ')}</p>
          <p class="meta">${m.ratings_count} ${pluralize(m.ratings_count, 'оценка', 'оценки', 'оценок')}</p>
        </div>
      </article>`
    )
    .join('');
  emptyMsg.hidden = movies.length > 0;
}

async function loadGenres() {
  const genres = await api('/api/genres');
  const selected = genreEl.value;
  genreEl.innerHTML =
    '<option value="">Все жанры</option>' +
    genres.map((g) => `<option value="${esc(g)}">${esc(g)}</option>`).join('');
  genreEl.value = selected;
}

// ---------- Окно фильма ----------
function renderStars() {
  $('#stars').innerHTML =
    Array.from({ length: 10 }, (_, i) => {
      const n = i + 1;
      return `<button type="button" class="star ${n <= currentScore ? 'on' : ''}" data-score="${n}" aria-label="${n}">★</button>`;
    }).join('') + `<span class="score-label">${currentScore ? currentScore + ' / 10' : 'выберите оценку'}</span>`;
}

async function openMovie(id) {
  const m = await api('/api/movies/' + id);
  currentMovieId = id;
  currentScore = 0;
  $('#rateForm').reset();
  $('#rateError').hidden = true;
  renderStars();

  $('#mTitle').textContent = m.title;
  $('#mMeta').textContent = [m.year, m.genre, m.director && 'реж. ' + m.director].filter(Boolean).join(' · ');
  $('#mAvg').textContent = m.avg_rating ? m.avg_rating : '–';
  $('#mCount').textContent = `${m.ratings_count} ${pluralize(m.ratings_count, 'оценка', 'оценки', 'оценок')}`;
  $('#mDesc').textContent = m.description || '';
  renderReviews(m.ratings);
  if (!movieDialog.open) movieDialog.showModal();
}

function renderReviews(list) {
  $('#reviews').innerHTML = list.length
    ? list
        .map(
          (r) => `
        <li class="review">
          <div class="review-head"><strong>${esc(r.author)}</strong><span class="review-score">★ ${r.score}/10</span></div>
          ${r.comment ? `<p>${esc(r.comment)}</p>` : ''}
        </li>`
        )
        .join('')
    : '<li class="meta">Пока нет отзывов — будьте первым!</li>';
}

// ---------- События ----------
grid.addEventListener('click', (e) => {
  const card = e.target.closest('.card');
  if (card) openMovie(card.dataset.id);
});

$('#stars').addEventListener('click', (e) => {
  const btn = e.target.closest('.star');
  if (!btn) return;
  currentScore = Number(btn.dataset.score);
  renderStars();
});

$('#rateForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const err = $('#rateError');
  err.hidden = true;
  if (!currentScore) {
    err.textContent = 'Выберите оценку от 1 до 10';
    err.hidden = false;
    return;
  }
  try {
    await api(`/api/movies/${currentMovieId}/ratings`, {
      method: 'POST',
      body: JSON.stringify({
        score: currentScore,
        author: $('#rAuthor').value,
        comment: $('#rComment').value,
      }),
    });
    await openMovie(currentMovieId);
    loadMovies();
  } catch (ex) {
    err.textContent = ex.message;
    err.hidden = false;
  }
});

$('#deleteBtn').addEventListener('click', async () => {
  if (!confirm('Удалить этот фильм вместе со всеми оценками?')) return;
  await api('/api/movies/' + currentMovieId, { method: 'DELETE' });
  movieDialog.close();
  loadGenres();
  loadMovies();
});

$('#addBtn').addEventListener('click', () => {
  $('#addForm').reset();
  $('#addError').hidden = true;
  addDialog.showModal();
});

$('#addForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const err = $('#addError');
  err.hidden = true;
  const body = Object.fromEntries(new FormData(e.target).entries());
  try {
    const movie = await api('/api/movies', { method: 'POST', body: JSON.stringify(body) });
    addDialog.close();
    await loadGenres();
    await loadMovies();
    openMovie(movie.id);
  } catch (ex) {
    err.textContent = ex.message;
    err.hidden = false;
  }
});

document.querySelectorAll('[data-close]').forEach((b) =>
  b.addEventListener('click', () => b.closest('dialog').close())
);
[movieDialog, addDialog].forEach((d) =>
  d.addEventListener('click', (e) => { if (e.target === d) d.close(); })
);

let timer;
searchEl.addEventListener('input', () => {
  clearTimeout(timer);
  timer = setTimeout(loadMovies, 250);
});
genreEl.addEventListener('change', loadMovies);
sortEl.addEventListener('change', loadMovies);

loadGenres();
loadMovies();
