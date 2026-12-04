package com.theatre.booking.service;

import com.theatre.booking.config.TheatreConfig;
import com.theatre.booking.dto.MovieDTO;
import com.theatre.booking.dto.ShowDTO;
import com.theatre.booking.entity.Movie;
import com.theatre.booking.entity.MovieShow;
import com.theatre.booking.exception.BookingNotFoundException;
import com.theatre.booking.exception.ConflictException;
import com.theatre.booking.repository.MovieRepository;
import com.theatre.booking.repository.ShowRepository;
import com.theatre.booking.repository.TheatreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ShowService {
    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository bookingRepository;
    private final TheatreConfig config;

    public ShowService(ShowRepository showRepository, MovieRepository movieRepository,
                       TheatreRepository bookingRepository, TheatreConfig config) {
        this.showRepository = showRepository; this.movieRepository = movieRepository;
        this.bookingRepository = bookingRepository; this.config = config;
    }

    @Transactional(readOnly = true)
    public List<MovieDTO> getMovies() {
        return movieRepository.findAll().stream()
                .map(m -> new MovieDTO(m.getMovieId(), m.getMovieName(), m.getGenre(), m.getDurationMinutes())).toList();
    }

    @Transactional(readOnly = true)
    public List<ShowDTO> getShows(Integer movieId, LocalDate date) {
        return showRepository.findAllByOrderByShowDateAscShowTimeAscAudiNumberAsc().stream()
                .filter(s -> movieId == null || s.getMovie().getMovieId().equals(movieId))
                .filter(s -> date == null || s.getShowDate().equals(date))
                .map(this::toDto).toList();
    }

    public ShowDTO addShow(ShowDTO dto) {
        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Selected movie does not exist"));
        if (dto.getAudiNumber() < 1 || dto.getAudiNumber() > config.getAudis())
            throw new IllegalArgumentException("Audi number must be between 1 and " + config.getAudis());
        String time = dto.getShowTime().trim();
        if (!config.getShowTimes().contains(time))
            throw new IllegalArgumentException("Show time must be one of " + config.getShowTimes());
        if (dto.getShowDate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Cannot add a show in the past");
        if (showRepository.existsByAudiNumberAndShowDateAndShowTime(dto.getAudiNumber(), dto.getShowDate(), time))
            throw new ConflictException("Audi " + dto.getAudiNumber() + " already has a show on "
                    + dto.getShowDate() + " at " + time);
        MovieShow s = new MovieShow();
        s.setMovie(movie);
        s.setAudiNumber(dto.getAudiNumber());
        s.setShowDate(dto.getShowDate());
        s.setShowTime(time);
        return toDto(showRepository.save(s));
    }

    public void deleteShow(Integer id) {
        MovieShow s = showRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Show not found with ID: " + id));
        if (bookingRepository.countByShow_ShowId(id) > 0)
            throw new ConflictException("This show already has bookings. Cancel those bookings before deleting the show");
        showRepository.delete(s);
    }

    private ShowDTO toDto(MovieShow s) {
        ShowDTO d = new ShowDTO();
        d.setShowId(s.getShowId());
        d.setMovieId(s.getMovie().getMovieId());
        d.setMovieName(s.getMovie().getMovieName());
        d.setAudiNumber(s.getAudiNumber());
        d.setShowDate(s.getShowDate());
        d.setShowTime(s.getShowTime());
        Long taken = bookingRepository.countSeats(s.getShowId(), -1);
        d.setTotalSeats(config.getSeatsPerShow());
        d.setAvailableSeats(config.getSeatsPerShow() - (taken == null ? 0 : taken.intValue()));
        return d;
    }
}
