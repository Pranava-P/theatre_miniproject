package com.theatre.booking.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class ShowDTO {
    private Integer showId;
    @NotNull(message = "Please select a movie")
    private Integer movieId;
    private String movieName;
    @NotNull(message = "Please select an audi")
    @Min(value = 1, message = "Invalid audi number")
    private Integer audiNumber;
    @NotNull(message = "Show date is required")
    private LocalDate showDate;
    @NotBlank(message = "Please select a show time")
    private String showTime;
    private Integer totalSeats;
    private Integer availableSeats;

    public Integer getShowId() { return showId; }
    public void setShowId(Integer showId) { this.showId = showId; }
    public Integer getMovieId() { return movieId; }
    public void setMovieId(Integer movieId) { this.movieId = movieId; }
    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }
    public Integer getAudiNumber() { return audiNumber; }
    public void setAudiNumber(Integer audiNumber) { this.audiNumber = audiNumber; }
    public LocalDate getShowDate() { return showDate; }
    public void setShowDate(LocalDate showDate) { this.showDate = showDate; }
    public String getShowTime() { return showTime; }
    public void setShowTime(String showTime) { this.showTime = showTime; }
    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }
    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }
}
