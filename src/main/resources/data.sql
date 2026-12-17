INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Интерстеллар', 'MOVIE', 'Фантастика', 2014,
       'Когда засуха, пыльные бури и вымирание растений приводят человечество к продовольственному кризису, коллектив исследователей отправляется сквозь червоточину.',
       '/posters/interstellar.svg',
       'https://www.youtube.com/embed/zSWdZVtXT7E',
       'https://kinogo.online/filmy/14187-interstellar.html', 14
WHERE NOT EXISTS (SELECT 1 FROM movies);

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Начало', 'MOVIE', 'Фантастика', 2010,
       'Кобб — талантливый вор, лучший из лучших в опасном искусстве извлечения: он крадет ценные секреты из глубин подсознания во время сна.',
       '/posters/inception.svg',
       'https://www.youtube.com/embed/YoHD9XEInc0',
       'https://kinogo.online/search/%D0%9D%D0%B0%D1%87%D0%B0%D0%BB%D0%BE', 9
WHERE (SELECT COUNT(*) FROM movies) = 1;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Человек-паук: Нет пути домой', 'MOVIE', 'Экшн', 2021,
       'Жизнь и репутация Питера Паркера оказываются под угрозой. Он просит помощи у Доктора Стрэнджа, но заклинание открывает мультивселенную.',
       '/posters/spiderman.svg',
       'https://www.youtube.com/embed/JfVOs4VSpmA',
       'https://kinogo.online/filmy/47174-chelovek-pauk-net-puti-domoj.html', 21
WHERE (SELECT COUNT(*) FROM movies) = 2;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Дюна: Часть вторая', 'MOVIE', 'Фантастика', 2024,
       'Пол Атрейдес объединяется с Чани и фременами, чтобы отомстить заговорщикам, уничтожившим его семью.',
       '/posters/dune2.svg',
       'https://www.youtube.com/embed/Way9Dexny3w',
       'https://kinogo.online/search/%D0%94%D1%8E%D0%BD%D0%B0%3A%20%D0%A7%D0%B0%D1%81%D1%82%D1%8C%20%D0%B2%D1%82%D0%BE%D1%80%D0%B0%D1%8F', 18
WHERE (SELECT COUNT(*) FROM movies) = 3;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT '1+1', 'MOVIE', 'Драма', 2011,
       'Пострадав в результате несчастного случая, богатый аристократ нанимает в помощники человека, который менее всего подходит для этой работы.',
       '/posters/intouchables.svg',
       'https://www.youtube.com/embed/34WIbmXkewU',
       'https://kinogo.online/filmy/6361-11.html', 11
WHERE (SELECT COUNT(*) FROM movies) = 4;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Во все тяжкие', 'SERIES', 'Драма', 2008,
       'Школьный учитель химии Уолтер Уайт узнаёт о тяжёлом диагнозе и начинает производить метамфетамин, чтобы обеспечить семью.',
       '/posters/breaking_bad.svg',
       'https://www.youtube.com/embed/HhesaQXLuRY',
       'https://kinogo.online/search/%D0%92%D0%BE%20%D0%B2%D1%81%D0%B5%20%D1%82%D1%8F%D0%B6%D0%BA%D0%B8%D0%B5', 16
WHERE (SELECT COUNT(*) FROM movies) = 5;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Лучше звоните Солу', 'SERIES', 'Криминал', 2015,
       'История превращения мелкого адвоката Джимми Макгилла в харизматичного дельца Сола Гудмана за шесть лет до событий «Во все тяжкие».',
       '/posters/better_call_saul.svg',
       'https://www.youtube.com/embed/9q4qz9KVbQE',
       'https://kinogo.online/serialy/34317-luchshe-zvonite-solu.html', 15
WHERE (SELECT COUNT(*) FROM movies) = 6;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Менталист', 'SERIES', 'Детектив', 2008,
       'Независимый консультант Патрик Джейн использует обострённую наблюдательность и психологию, чтобы раскрывать сложные преступления.',
       '/posters/mentalist.svg',
       'https://www.youtube.com/embed/tCpWJyG_MGY',
       'https://kinogo.online/search/%D0%9C%D0%B5%D0%BD%D1%82%D0%B0%D0%BB%D0%B8%D1%81%D1%82', 12
WHERE (SELECT COUNT(*) FROM movies) = 7;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Вне кампуса', 'SERIES', 'Драма', 2024,
       'Студенческая жизнь, дружба, отношения и непростые выборы героев за пределами университетских аудиторий.',
       '/posters/off_campus.svg',
       NULL,
       'https://kinogo.online/serialy/116912-vne-kampusa.html', 10
WHERE (SELECT COUNT(*) FROM movies) = 8;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Ходячие мертвецы', 'SERIES', 'Хоррор', 2010,
       'После зомби-апокалипсиса группа выживших во главе с Риком Граймсом пытается найти безопасное место и сохранить человечность.',
       '/posters/walking_dead.svg',
       'https://www.youtube.com/embed/sfAc2U20uyg',
       'https://kinogo.online/zarubezhnye-serialy/29-hodjachie-mertvecy.html', 17
WHERE (SELECT COUNT(*) FROM movies) = 9;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Декстер', 'SERIES', 'Триллер', 2006,
       'Днём Декстер Морган — судмедэксперт по брызгам крови в полиции Майами, а ночью — линчеватель, охотящийся на убийц.',
       '/posters/dexter.svg',
       'https://www.youtube.com/embed/YQeUmSD1c3g',
       'https://kinogo.online/serialy/33564-dekster.html', 18
WHERE (SELECT COUNT(*) FROM movies) = 10;

INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url, together_votes)
SELECT 'Гонщики кампуса', 'SERIES', 'Экшн', 2024,
       'Высокие скорости, уличный драйв, командный дух и соперничество за пределами привычной студенческой рутины.',
       '/posters/campus_racers.svg',
       NULL,
       'https://kinogo.online/search/%D0%93%D0%BE%D0%BD%D1%89%D0%B8%D0%BA%D0%B8%20%D0%BA%D0%B0%D0%BC%D0%BF%D1%83%D1%81%D0%B0', 13
WHERE (SELECT COUNT(*) FROM movies) = 11;

INSERT INTO ratings (movie_id, author, score, comment)
SELECT 1, 'Армен', 10, 'Музыка Циммера и финал просто разрывают.'
WHERE NOT EXISTS (SELECT 1 FROM ratings);

INSERT INTO ratings (movie_id, author, score, comment)
SELECT 3, 'Давид', 9, 'Лучший фан-сервис и отличный экшн!'
WHERE (SELECT COUNT(*) FROM ratings) = 1;

INSERT INTO ratings (movie_id, author, score, comment)
SELECT 4, 'Ани', 10, 'Обязательно смотреть на большом экране с хорошим звуком.'
WHERE (SELECT COUNT(*) FROM ratings) = 2;

INSERT INTO ratings (movie_id, author, score, comment)
SELECT 6, 'Армен', 10, 'Один из лучших сериалов в истории.'
WHERE (SELECT COUNT(*) FROM ratings) = 3;

INSERT INTO ratings (movie_id, author, score, comment)
SELECT 11, 'Давид', 9, 'Атмосфера Майами и напряжение в каждой серии.'
WHERE (SELECT COUNT(*) FROM ratings) = 4;

INSERT INTO watch_places (movie_id, name, place_type, url, note)
SELECT 1, 'Discord — Кино-вечер', 'ONLINE', 'https://discord.com', 'Сбор в пятницу в 21:00, включаем 4K стрим'
WHERE NOT EXISTS (SELECT 1 FROM watch_places);

INSERT INTO watch_places (movie_id, name, place_type, url, note)
SELECT 1, 'Кинотеатр «Москва»', 'OFFLINE', 'https://moscowcinema.com', 'Улица Абовяна, вечерний сеанс'
WHERE (SELECT COUNT(*) FROM watch_places) = 1;

INSERT INTO watch_places (movie_id, name, place_type, url, note)
SELECT 3, 'Teleparty (Netflix)', 'ONLINE', 'https://www.teleparty.com', 'Синхронный просмотр с общим чатом'
WHERE (SELECT COUNT(*) FROM watch_places) = 2;

INSERT INTO watch_places (movie_id, name, place_type, url, note)
SELECT 4, 'Cinema Star (Dalma Garden Mall)', 'OFFLINE', 'https://cinemastar.am', 'Зал IMAX, лучшие места в 7 ряду'
WHERE (SELECT COUNT(*) FROM watch_places) = 3;

INSERT INTO watch_places (movie_id, name, place_type, url, note)
SELECT 6, 'Discord — Марафон сериалов', 'ONLINE', 'https://discord.com', 'Смотрим по 2 серии каждый вечер'
WHERE (SELECT COUNT(*) FROM watch_places) = 4;
