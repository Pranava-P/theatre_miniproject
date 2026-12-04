package com.theatre.booking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "MovieShows", uniqueConstraints =
        @UniqueConstraint(name = "uk_audi_date_time", columnNames = {"AudiNumber", "ShowDate", "ShowTime"}))
public class MovieShow {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ShowID")
    private Integer showId;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "MovieID", nullable = false)
    private Movie movie;
    @Column(name = "AudiNumber", nullable = false)
    private Integer audiNumber;
    @Column(name = "ShowDate", nullable = false)
    private LocalDate showDate;
    @Column(name = "ShowTime", nullable = false, length = 20)
    private String showTime;

    public Integer getShowId() { return showId; }
    public Movie getMovie() { return movie; }
    public void setMovie(Movie movie) { this.movie = movie; }
    public Integer getAudiNumber() { return audiNumber; }
    public void setAudiNumber(Integer audiNumber) { this.audiNumber = audiNumber; }
    public LocalDate getShowDate() { return showDate; }
    public void setShowDate(LocalDate showDate) { this.showDate = showDate; }
    public String getShowTime() { return showTime; }
    public void setShowTime(String showTime) { this.showTime = showTime; }
}
