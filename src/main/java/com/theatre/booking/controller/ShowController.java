package com.theatre.booking.controller;

import com.theatre.booking.config.TheatreConfig;
import com.theatre.booking.dto.MovieDTO;
import com.theatre.booking.dto.ShowDTO;
import com.theatre.booking.entity.SeatType;
import com.theatre.booking.service.ShowService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/v1")
public class ShowController {
    private final ShowService showService;
    private final TheatreConfig config;

    public ShowController(ShowService showService, TheatreConfig config) {
        this.showService = showService; this.config = config;
    }

    @GetMapping("/movies")
    public ResponseEntity<List<MovieDTO>> movies() { return ResponseEntity.ok(showService.getMovies()); }

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> config() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("seatsPerShow", config.getSeatsPerShow());
        m.put("showTimes", config.getShowTimes());
        m.put("audis", IntStream.rangeClosed(1, config.getAudis()).boxed().toList());
        m.put("seatTypes", Arrays.stream(SeatType.values())
                .map(t -> Map.of("name", t.name(), "price", t.getPrice())).toList());
        return ResponseEntity.ok(m);
    }

    @GetMapping("/shows")
    public ResponseEntity<List<ShowDTO>> shows(
            @RequestParam(required = false) Integer movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(showService.getShows(movieId, date));
    }

    @PostMapping("/shows")
    public ResponseEntity<ShowDTO> addShow(@Valid @RequestBody ShowDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(showService.addShow(dto));
    }

    @DeleteMapping("/shows/{id}")
    public ResponseEntity<Void> deleteShow(@PathVariable Integer id) {
        showService.deleteShow(id);
        return ResponseEntity.noContent().build();
    }
}
