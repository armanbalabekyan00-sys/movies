const DEFAULT_POSTER = '/posters/interstellar.svg';

const searchInput = document.getElementById('searchInput');
const genreSelect = document.getElementById('genreSelect');
const sortSelect = document.getElementById('sortSelect');
const moviesGrid = document.getElementById('moviesGrid');

let currentType = 'ALL';
let searchTimer = null;

document.addEventListener('DOMContentLoaded', () => {
  loadGenres();
  loadMovies();

  document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
      btn.classList.add('active');
      currentType = btn.dataset.type;
      loadMovies();
    });
  });

  searchInput.addEventListener('input', () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(loadMovies, 300);
  });

  genreSelect.addEventListener('change', loadMovies);
  sortSelect.addEventListener('change', loadMovies);

  document.getElementById('openAddMovieBtn').addEventListener('click', () => openModal('addMovieModal'));
  document.querySelectorAll('[data-close]').forEach(el => {
    el.addEventListener('click', () => closeModal(el.dataset.close));
  });
  document.getElementById('addMovieForm').addEventListener('submit', handleAddMovie);
});

function openModal(id) { document.getElementById(id).classList.remove('hidden'); }
function closeModal(id) { document.getElementById(id).classList.add('hidden'); }

async function loadGenres() {
  const res = await fetch('/api/genres');
  const genres = await res.json();
  const current = genreSelect.value;
  genreSelect.innerHTML = '<option value="ALL">Все жанры</option>';
  genres.forEach(g => {
    const opt = document.createElement('option');
    opt.value = g;
    opt.textContent = g;
    genreSelect.appendChild(opt);
  });
  if (genres.includes(current)) genreSelect.value = current;
}

async function loadMovies() {
  const params = new URLSearchParams();
  if (searchInput.value.trim()) params.set('search', searchInput.value.trim());
  if (genreSelect.value && genreSelect.value !== 'ALL') params.set('genre', genreSelect.value);
  if (currentType && currentType !== 'ALL') params.set('type', currentType);
  params.set('sort', sortSelect.value);

  const res = await fetch('/api/movies?' + params.toString());
  const movies = await res.json();

  if (!movies.length) {
    moviesGrid.innerHTML = '<p style="color:#98a2b3;">Ничего не найдено. Добавьте первый фильм или сериал!</p>';
    return;
  }

  moviesGrid.innerHTML = movies.map(m => {
    const isSeries = m.contentType === 'SERIES';
    return `
      <article class="movie-card glass" onclick="openMovieDetail(${m.id})">
        <div class="poster-wrap">
          <img src="${escapeHtml(m.posterUrl || DEFAULT_POSTER)}" alt="${escapeHtml(m.title)}" onerror="this.src='${DEFAULT_POSTER}'" />
          <span class="badge-type ${isSeries ? 'badge-series' : 'badge-movie'}">${isSeries ? 'Сериал' : 'Фильм'}</span>
          <span class="badge-rating">★ ${m.avgRating.toFixed(1)} (${m.ratingCount})</span>
          <span class="badge-places">📍 Мест: ${m.placeCount}</span>
        </div>
        <div class="card-body">
          <div class="card-meta">${escapeHtml(m.genre)} • ${m.releaseYear}</div>
          <h3 class="card-title">${escapeHtml(m.title)}</h3>
          <p class="card-desc">${escapeHtml(m.description || 'Описание отсутствует.')}</p>
          <div class="card-footer">
            <button class="vote-btn" onclick="event.stopPropagation(); voteMovie(${m.id}, this)">
              🍿 Хочу вместе (${m.togetherVotes})
            </button>
            ${m.watchUrl ? `<a class="btn-watch" href="${escapeHtml(m.watchUrl)}" target="_blank" rel="noopener" onclick="event.stopPropagation()">▶ Смотреть</a>` : `<span style="font-size:13px;color:#98a2b3;">Открыть →</span>`}
          </div>
        </div>
      </article>
    `;
  }).join('');
}

async function voteMovie(id, btn) {
  const res = await fetch(`/api/movies/${id}/vote`, { method: 'POST' });
  const data = await res.json();
  if (btn) btn.textContent = `🍿 Хочу вместе (${data.togetherVotes})`;
}

async function handleAddMovie(e) {
  e.preventDefault();
  const fd = new FormData(e.target);
  const payload = {
    title: fd.get('title'),
    contentType: fd.get('contentType'),
    genre: fd.get('genre'),
    releaseYear: Number(fd.get('releaseYear')),
    watchUrl: fd.get('watchUrl'),
    posterUrl: fd.get('posterUrl'),
    trailerUrl: fd.get('trailerUrl'),
    description: fd.get('description')
  };

  const res = await fetch('/api/movies', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });

  if (res.ok) {
    e.target.reset();
    closeModal('addMovieModal');
    await loadGenres();
    await loadMovies();
  }
}

async function openMovieDetail(id) {
  const res = await fetch(`/api/movies/${id}`);
  if (!res.ok) return;
  const { movie, ratings, places } = await res.json();
  const isSeries = movie.contentType === 'SERIES';

  const detailBody = document.getElementById('detailBody');
  detailBody.innerHTML = `
    <div class="detail-header">
      <img class="detail-poster" src="${escapeHtml(movie.posterUrl || DEFAULT_POSTER)}" onerror="this.src='${DEFAULT_POSTER}'" />
      <div>
        <div class="card-meta" style="margin-bottom:6px;">${isSeries ? 'СЕРИАЛ' : 'ФИЛЬМ'} • ${escapeHtml(movie.genre)} • ${movie.releaseYear}</div>
        <h2 style="font-size:28px;margin-bottom:10px;">${escapeHtml(movie.title)}</h2>
        <p style="color:#cbd5e1;line-height:1.6;margin-bottom:14px;">${escapeHtml(movie.description || '')}</p>
        <div style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
          ${movie.watchUrl ? `<a class="btn btn-primary" href="${escapeHtml(movie.watchUrl)}" target="_blank" rel="noopener">▶ Смотреть</a>` : ''}
          <span class="badge-rating" style="position:static;">★ ${movie.avgRating.toFixed(1)} (${movie.ratingCount} отзывов)</span>
          <button class="vote-btn" onclick="voteMovie(${movie.id}, this)">🍿 Хочу вместе (${movie.togetherVotes})</button>
          <button class="btn btn-danger" onclick="deleteMovie(${movie.id})">Удалить</button>
        </div>
      </div>
    </div>

    ${movie.trailerUrl ? `<div class="trailer-wrap"><iframe src="${escapeHtml(movie.trailerUrl)}" allowfullscreen></iframe></div>` : ''}

    <div class="section-title"><span>📍 Где посмотреть вместе (${places.length})</span></div>
    <div>
      ${places.length ? places.map(p => `
        <div class="place-card">
          <div>
            <div style="margin-bottom:4px;">
              <span class="tag ${p.placeType === 'ONLINE' ? 'tag-online' : 'tag-offline'}">${p.placeType}</span>
              <strong>${escapeHtml(p.name)}</strong>
            </div>
            ${p.note ? `<div style="font-size:13px;color:#98a2b3;margin-bottom:4px;">${escapeHtml(p.note)}</div>` : ''}
            ${p.url ? `<a class="place-link" href="${escapeHtml(p.url)}" target="_blank" rel="noopener">Перейти к месту / комнате →</a>` : ''}
          </div>
          <button class="btn btn-secondary" style="padding:6px 10px;font-size:12px;" onclick="deletePlace(${movie.id}, ${p.id})">Удалить</button>
        </div>
      `).join('') : '<p style="color:#98a2b3;font-size:14px;margin-bottom:10px;">Пока нет мест. Предложите Discord, Teleparty или кинотеатр!</p>'}
    </div>

    <form id="addPlaceForm" class="form-stack glass" style="padding:14px;margin-bottom:20px;">
      <strong style="font-size:14px;">Добавить место для совместного просмотра</strong>
      <div class="form-row">
        <input type="text" name="name" placeholder="Название (Discord, Teleparty, Кино Москва)" required />
        <select name="placeType">
          <option value="ONLINE">ONLINE</option>
          <option value="OFFLINE">OFFLINE</option>
        </select>
      </div>
      <input type="url" name="url" placeholder="Ссылка на комнату или сайт кинотеатра" />
      <input type="text" name="note" placeholder="Комментарий (напр. сбор в 21:00, зал 3)" />
      <button type="submit" class="btn btn-primary">Добавить место</button>
    </form>

    <div class="section-title"><span>💬 Отзывы (${ratings.length})</span></div>
    <form id="addRatingForm" class="form-stack glass" style="padding:14px;margin-bottom:14px;">
      <div class="form-row">
        <input type="text" name="author" placeholder="Ваше имя *" required />
        <input type="number" name="score" min="1" max="10" value="9" required />
      </div>
      <textarea name="comment" rows="2" placeholder="Ваш отзыв..."></textarea>
      <button type="submit" class="btn btn-secondary">Оставить оценку</button>
    </form>

    <div>
      ${ratings.map(r => `
        <div class="review-card">
          <div>
            <strong>${escapeHtml(r.author)}</strong>
            <span style="color:#f5b942;font-weight:700;margin-left:8px;">★ ${r.score}/10</span>
            <p style="font-size:14px;color:#cbd5e1;margin-top:4px;">${escapeHtml(r.comment || '')}</p>
          </div>
        </div>
      `).join('')}
    </div>
  `;

  document.getElementById('addPlaceForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    await fetch(`/api/movies/${id}/places`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: fd.get('name'),
        placeType: fd.get('placeType'),
        url: fd.get('url'),
        note: fd.get('note')
      })
    });
    await openMovieDetail(id);
    await loadMovies();
  });

  document.getElementById('addRatingForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    await fetch(`/api/movies/${id}/ratings`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        author: fd.get('author'),
        score: Number(fd.get('score')),
        comment: fd.get('comment')
      })
    });
    await openMovieDetail(id);
    await loadMovies();
  });

  openModal('detailModal');
}

async function deleteMovie(id) {
  if (!confirm('Удалить эту запись?')) return;
  await fetch(`/api/movies/${id}`, { method: 'DELETE' });
  closeModal('detailModal');
  await loadGenres();
  await loadMovies();
}

async function deletePlace(movieId, placeId) {
  await fetch(`/api/places/${placeId}`, { method: 'DELETE' });
  await openMovieDetail(movieId);
  await loadMovies();
}

function escapeHtml(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
