package com.theatre.booking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Movies")
public class Movie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MovieID")
    private Integer movieId;
    @Column(name = "MovieName", nullable = false, unique = true, length = 100)
    private String movieName;
    @Column(name = "Genre", length = 50)
    private String genre;
    @Column(name = "DurationMinutes")
    private Integer durationMinutes;

    public Movie() {}
    public Movie(String movieName, String genre, Integer durationMinutes) {
        this.movieName = movieName; this.genre = genre; this.durationMinutes = durationMinutes;
    }
    public Integer getMovieId() { return movieId; }
    public String getMovieName() { return movieName; }
    public String getGenre() { return genre; }
    public Integer getDurationMinutes() { return durationMinutes; }
}
