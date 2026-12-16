package com.seatforge.backend.catalogue.dto;

import java.time.LocalDate;

public class MovieSummaryResponse {

    private Long id;
    private String title;
    private String posterUrl;
    private Integer durationMinutes;
    private String certificate;
    private LocalDate releaseDate;

    public MovieSummaryResponse() {
    }

    public MovieSummaryResponse(
            Long id,
            String title,
            String posterUrl,
            Integer durationMinutes,
            String certificate,
            LocalDate releaseDate) {

        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.durationMinutes = durationMinutes;
        this.certificate = certificate;
        this.releaseDate = releaseDate;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public String getCertificate() {
        return certificate;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }
}