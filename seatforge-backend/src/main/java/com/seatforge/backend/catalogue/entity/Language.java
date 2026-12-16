package com.seatforge.backend.catalogue.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "languages",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_language_name",
                        columnNames = "name"
                ),
                @UniqueConstraint(
                        name = "uk_language_code",
                        columnNames = "code"
                )
        }
)
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 10)
    private String code;

    @ManyToMany(mappedBy = "languages")
    private Set<Movie> movies = new HashSet<>();

    public Language() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Set<Movie> getMovies() {
        return movies;
    }

    public void setMovies(Set<Movie> movies) {
        this.movies = movies;
    }
}
