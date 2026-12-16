package com.seatforge.backend.catalogue.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.Set;

public class MovieRequest {

    @NotBlank(message = "Movie title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    private String description;

    @Positive(message = "Duration must be positive")
    private Integer durationMinutes;

    private LocalDate releaseDate;

    @Size(max = 10)
    private String certificate;

    private String posterUrl;

    private String backdropUrl;

    private String trailerUrl;

    @NotEmpty(message = "At least one genre is required")
    private Set<@NotNull @Positive Long> genreIds;

    @NotEmpty(message = "At least one language is required")
    private Set<@NotNull @Positive Long> languageIds;

    public MovieRequest() {
    }

    // Getters and Setters

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getCertificate() {
        return certificate;
    }

    public void setCertificate(String certificate) {
        this.certificate = certificate;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getBackdropUrl() {
        return backdropUrl;
    }

    public void setBackdropUrl(String backdropUrl) {
        this.backdropUrl = backdropUrl;
    }

    public String getTrailerUrl() {
        return trailerUrl;
    }

    public void setTrailerUrl(String trailerUrl) {
        this.trailerUrl = trailerUrl;
    }

    public Set<Long> getGenreIds() {
        return genreIds;
    }

    public void setGenreIds(Set<Long> genreIds) {
        this.genreIds = genreIds;
    }

    public Set<Long> getLanguageIds() {
        return languageIds;
    }

    public void setLanguageIds(Set<Long> languageIds) {
        this.languageIds = languageIds;
    }
}