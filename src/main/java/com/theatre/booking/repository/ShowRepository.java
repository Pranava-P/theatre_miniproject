package com.theatre.booking.repository;

import com.theatre.booking.entity.MovieShow;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ShowRepository extends JpaRepository<MovieShow, Integer> {
    List<MovieShow> findAllByOrderByShowDateAscShowTimeAscAudiNumberAsc();
    boolean existsByAudiNumberAndShowDateAndShowTime(Integer audiNumber, LocalDate showDate, String showTime);

    /** Locks the show row so two people cannot oversell the same show at the same moment. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from MovieShow s where s.showId = :id")
    Optional<MovieShow> findForUpdate(@Param("id") Integer id);
}
