-- 1. Movies
CREATE TABLE movies (
                        id BIGSERIAL PRIMARY KEY,
                        title VARCHAR(200) NOT NULL,
                        description TEXT,
                        duration_minutes INTEGER,
                        release_date DATE,
                        certificate VARCHAR(10),
                        poster_url TEXT,
                        backdrop_url TEXT,
                        trailer_url TEXT,
                        status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
                        created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT chk_movie_duration
                            CHECK (duration_minutes IS NULL OR duration_minutes > 0),

                        CONSTRAINT chk_movie_status
                            CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
);

-- 2. Genres
CREATE TABLE genres (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(50) NOT NULL,

                        CONSTRAINT uk_genre_name UNIQUE (name)
);

-- 3. Languages
CREATE TABLE languages (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(50) NOT NULL,
                           code VARCHAR(10) NOT NULL,

                           CONSTRAINT uk_language_name UNIQUE (name),
                           CONSTRAINT uk_language_code UNIQUE (code)
);

-- 4. Movie-Genre relationship
CREATE TABLE movie_genres (
                              movie_id BIGINT NOT NULL,
                              genre_id BIGINT NOT NULL,

                              PRIMARY KEY (movie_id, genre_id),

                              CONSTRAINT fk_movie_genres_movie
                                  FOREIGN KEY (movie_id)
                                      REFERENCES movies(id)
                                      ON DELETE CASCADE,

                              CONSTRAINT fk_movie_genres_genre
                                  FOREIGN KEY (genre_id)
                                      REFERENCES genres(id)
                                      ON DELETE CASCADE
);

-- 5. Movie-Language relationship
CREATE TABLE movie_languages (
                                 movie_id BIGINT NOT NULL,
                                 language_id BIGINT NOT NULL,

                                 PRIMARY KEY (movie_id, language_id),

                                 CONSTRAINT fk_movie_languages_movie
                                     FOREIGN KEY (movie_id)
                                         REFERENCES movies(id)
                                         ON DELETE CASCADE,

                                 CONSTRAINT fk_movie_languages_language
                                     FOREIGN KEY (language_id)
                                         REFERENCES languages(id)
                                         ON DELETE CASCADE
);

-- Indexes
CREATE INDEX idx_movies_status
    ON movies(status);

CREATE INDEX idx_movies_title
    ON movies(title);

CREATE INDEX idx_movie_genres_genre_id
    ON movie_genres(genre_id);

CREATE INDEX idx_movie_languages_language_id
    ON movie_languages(language_id);