package com.theatre.booking.repository;

import com.theatre.booking.entity.TheatreBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TheatreRepository extends JpaRepository<TheatreBooking, Integer> {
    List<TheatreBooking> findByShow_ShowDate(LocalDate showDate);
    List<TheatreBooking> findByShow_Movie_MovieNameIgnoreCase(String movieName);
    List<TheatreBooking> findByCustomerNameIgnoreCase(String customerName);
    long countByShow_ShowId(Integer showId);

    /** Seats already booked for a show, ignoring one booking (used when editing). Returns null if none. */
    @Query("select sum(b.seatsBooked) from TheatreBooking b where b.show.showId = :showId and b.bookingId <> :excludeId")
    Long countSeats(@Param("showId") Integer showId, @Param("excludeId") Integer excludeId);

    @Query("select distinct b.customerName from TheatreBooking b order by b.customerName")
    List<String> findDistinctCustomerNames();
}
