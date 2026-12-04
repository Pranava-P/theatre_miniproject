package com.theatre.booking.service;

import com.theatre.booking.config.TheatreConfig;
import com.theatre.booking.dto.TheatreBookingDTO;
import com.theatre.booking.entity.MovieShow;
import com.theatre.booking.entity.SeatType;
import com.theatre.booking.entity.TheatreBooking;
import com.theatre.booking.exception.BookingNotFoundException;
import com.theatre.booking.exception.ConflictException;
import com.theatre.booking.repository.ShowRepository;
import com.theatre.booking.repository.TheatreRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TheatreServiceImpl implements TheatreService {

    private final TheatreRepository repository;
    private final ShowRepository showRepository;
    private final TheatreConfig config;

    public TheatreServiceImpl(TheatreRepository repository, ShowRepository showRepository, TheatreConfig config) {
        this.repository = repository; this.showRepository = showRepository; this.config = config;
    }

    @Override
    public TheatreBookingDTO addBooking(TheatreBookingDTO dto) {
        TheatreBooking booking = new TheatreBooking();
        apply(dto, booking, -1);
        return toDto(repository.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TheatreBookingDTO> getAllBookings() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "bookingId")).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TheatreBookingDTO getBookingById(Integer id) { return toDto(find(id)); }

    @Override
    public TheatreBookingDTO updateBooking(Integer id, TheatreBookingDTO dto) {
        TheatreBooking booking = find(id);
        apply(dto, booking, id);
        return toDto(repository.save(booking));
    }

    @Override
    public void deleteBooking(Integer id) { repository.delete(find(id)); }

    @Override
    @Transactional(readOnly = true)
    public List<TheatreBookingDTO> reportByDate(LocalDate showDate) {
        if (showDate == null) throw new IllegalArgumentException("Show date is required");
        return repository.findByShow_ShowDate(showDate).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TheatreBookingDTO> reportByMovie(String movieName) {
        if (movieName == null || movieName.isBlank()) throw new IllegalArgumentException("Movie name must not be blank");
        return repository.findByShow_Movie_MovieNameIgnoreCase(movieName.trim()).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TheatreBookingDTO> reportByCustomer(String customerName) {
        if (customerName == null || customerName.isBlank()) throw new IllegalArgumentException("Customer name must not be blank");
        return repository.findByCustomerNameIgnoreCase(customerName.trim()).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getCustomerNames() { return repository.findDistinctCustomerNames(); }

    // ---------- helpers ----------

    private TheatreBooking find(Integer id) {
        return repository.findById(id).orElseThrow(() -> new BookingNotFoundException(id));
    }

    /** Validates, checks seat availability, and calculates price and total. Never trusts client totals. */
    private void apply(TheatreBookingDTO dto, TheatreBooking b, Integer excludeId) {
        if (dto.getCustomerName() == null || dto.getCustomerName().isBlank())
            throw new IllegalArgumentException("Customer name must not be blank");
        if (dto.getShowId() == null)
            throw new IllegalArgumentException("Please select a show");
        if (dto.getSeatsBooked() == null || dto.getSeatsBooked() <= 0)
            throw new IllegalArgumentException("Seats booked must be greater than zero");
        SeatType type = parseSeatType(dto.getSeatType());

        MovieShow show = showRepository.findForUpdate(dto.getShowId())
                .orElseThrow(() -> new IllegalArgumentException("Selected show does not exist"));
        if (show.getShowDate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Cannot book a show that has already taken place");

        Long taken = repository.countSeats(show.getShowId(), excludeId);
        long available = config.getSeatsPerShow() - (taken == null ? 0 : taken);
        if (dto.getSeatsBooked() > available)
            throw new ConflictException(available <= 0 ? "This show is sold out"
                    : "Only " + available + " seat(s) left for this show");

        BigDecimal unitPrice = type.getPrice();
        b.setCustomerName(dto.getCustomerName().trim());
        b.setShow(show);
        b.setSeatType(type);
        b.setSeatsBooked(dto.getSeatsBooked());
        b.setUnitPrice(unitPrice);
        b.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(dto.getSeatsBooked())).setScale(2, RoundingMode.HALF_UP));
    }

    private SeatType parseSeatType(String value) {
        try {
            return SeatType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Seat type must be one of BASE, SILVER, GOLD, ELITE");
        }
    }

    private TheatreBookingDTO toDto(TheatreBooking b) {
        TheatreBookingDTO d = new TheatreBookingDTO();
        d.setBookingId(b.getBookingId());
        d.setCustomerName(b.getCustomerName());
        d.setShowId(b.getShow().getShowId());
        d.setMovieId(b.getShow().getMovie().getMovieId());
        d.setMovieName(b.getShow().getMovie().getMovieName());
        d.setAudiNumber(b.getShow().getAudiNumber());
        d.setShowDate(b.getShow().getShowDate());
        d.setShowTime(b.getShow().getShowTime());
        d.setSeatType(b.getSeatType().name());
        d.setSeatsBooked(b.getSeatsBooked());
        d.setUnitPrice(b.getUnitPrice());
        d.setTotalAmount(b.getTotalAmount());
        return d;
    }
}
