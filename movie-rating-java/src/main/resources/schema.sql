CREATE TABLE IF NOT EXISTS movies (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  title        VARCHAR(200) NOT NULL,
  release_year INT,
  genre        VARCHAR(50),
  director     VARCHAR(100),
  description  VARCHAR(2000),
  poster_url   VARCHAR(500),
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ratings (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  movie_id   BIGINT NOT NULL,
  author     VARCHAR(50) NOT NULL,
  score      INT NOT NULL CHECK (score BETWEEN 1 AND 10),
  comment    VARCHAR(1000),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ratings_movie FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE
);
