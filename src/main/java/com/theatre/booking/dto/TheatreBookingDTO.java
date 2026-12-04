package com.theatre.booking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TheatreBookingDTO {
    private Integer bookingId;

    // ---- input fields ----
    @NotBlank(message = "Customer name must not be blank")
    @Size(max = 100, message = "Customer name must be at most 100 characters")
    private String customerName;
    @NotNull(message = "Please select a show")
    private Integer showId;
    @NotBlank(message = "Seat type is required")
    private String seatType;
    @NotNull(message = "Seats booked is required")
    @Min(value = 1, message = "Seats booked must be greater than zero")
    @Max(value = 100, message = "Seats booked must not exceed 100")
    private Integer seatsBooked;

    // ---- output-only fields (calculated by the backend, ignored on input) ----
    private Integer movieId;
    private String movieName;
    private Integer audiNumber;
    private LocalDate showDate;
    private String showTime;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Integer getShowId() { return showId; }
    public void setShowId(Integer showId) { this.showId = showId; }
    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }
    public Integer getSeatsBooked() { return seatsBooked; }
    public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; }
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
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}
