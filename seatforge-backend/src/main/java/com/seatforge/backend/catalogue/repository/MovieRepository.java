package com.seatforge.backend.catalogue.repository;

import com.seatforge.backend.catalogue.entity.Movie;
import com.seatforge.backend.catalogue.entity.MovieStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByStatus(MovieStatus status);

    List<Movie> findByTitleContainingIgnoreCaseAndStatus(
            String title,
            MovieStatus status
    );
}
