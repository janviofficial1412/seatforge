package com.seatforge.backend.catalogue.service;

import com.seatforge.backend.catalogue.dto.MovieRequest;
import com.seatforge.backend.catalogue.dto.MovieResponse;
import com.seatforge.backend.catalogue.entity.*;
import com.seatforge.backend.catalogue.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final LanguageRepository languageRepository;

    public MovieService(
            MovieRepository movieRepository,
            GenreRepository genreRepository,
            LanguageRepository languageRepository) {

        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.languageRepository = languageRepository;
    }

    @Transactional
    public MovieResponse createMovie(MovieRequest request) {

        Movie movie = new Movie();

        movie.setTitle(request.getTitle().trim());
        movie.setDescription(request.getDescription());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setCertificate(request.getCertificate());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setBackdropUrl(request.getBackdropUrl());
        movie.setTrailerUrl(request.getTrailerUrl());

        movie.setStatus(MovieStatus.DRAFT);

        Set<Genre> genres = resolveGenres(request.getGenreIds());
        Set<Language> languages = resolveLanguages(request.getLanguageIds());

        movie.setGenres(genres);
        movie.setLanguages(languages);

        Movie savedMovie = movieRepository.save(movie);

        return mapToResponse(savedMovie);
    }

    private Set<Genre> resolveGenres(Set<Long> genreIds) {

        Set<Genre> genres = new HashSet<>(
                genreRepository.findAllById(genreIds)
        );

        if (genres.size() != genreIds.size()) {
            throw new IllegalArgumentException(
                    "One or more genre IDs are invalid"
            );
        }

        return genres;
    }

    private Set<Language> resolveLanguages(Set<Long> languageIds) {

        Set<Language> languages = new HashSet<>(
                languageRepository.findAllById(languageIds)
        );

        if (languages.size() != languageIds.size()) {
            throw new IllegalArgumentException(
                    "One or more language IDs are invalid"
            );
        }

        return languages;
    }

    private MovieResponse mapToResponse(Movie movie) {

        MovieResponse response = new MovieResponse();

        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDescription(movie.getDescription());
        response.setDurationMinutes(movie.getDurationMinutes());
        response.setReleaseDate(movie.getReleaseDate());
        response.setCertificate(movie.getCertificate());
        response.setPosterUrl(movie.getPosterUrl());
        response.setBackdropUrl(movie.getBackdropUrl());
        response.setTrailerUrl(movie.getTrailerUrl());
        response.setStatus(movie.getStatus());

        response.setGenres(
                movie.getGenres()
                        .stream()
                        .map(Genre::getName)
                        .collect(Collectors.toSet())
        );

        response.setLanguages(
                movie.getLanguages()
                        .stream()
                        .map(Language::getName)
                        .collect(Collectors.toSet())
        );

        response.setCreatedAt(movie.getCreatedAt());
        response.setUpdatedAt(movie.getUpdatedAt());

        return response;
    }
}
