package com.theatre.booking.config;

import com.theatre.booking.entity.Manager;
import com.theatre.booking.entity.Movie;
import com.theatre.booking.entity.MovieShow;
import com.theatre.booking.repository.ManagerRepository;
import com.theatre.booking.repository.MovieRepository;
import com.theatre.booking.repository.ShowRepository;
import com.theatre.booking.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** First-run setup: manager account, the 5 fixed movies and 7 days of shows (3 audis x 3 shows per day). */
@Component
public class DataInitializer implements CommandLineRunner {
    private final ManagerRepository managerRepo;
    private final MovieRepository movieRepo;
    private final ShowRepository showRepo;
    private final AuthService authService;
    private final TheatreConfig config;

    @Value("${manager.email}")
    private String managerEmail;
    @Value("${manager.password}")
    private String managerPassword;

    public DataInitializer(ManagerRepository managerRepo, MovieRepository movieRepo, ShowRepository showRepo,
                           AuthService authService, TheatreConfig config) {
        this.managerRepo = managerRepo; this.movieRepo = movieRepo; this.showRepo = showRepo;
        this.authService = authService; this.config = config;
    }

    @Override
    public void run(String... args) {
        if (!managerRepo.existsByEmailIgnoreCase(managerEmail)) {
            managerRepo.save(new Manager(managerEmail.trim(), authService.hash(managerPassword)));
        }
        if (movieRepo.count() == 0) {
            List<Movie> movies = movieRepo.saveAll(List.of(
                    new Movie("Interstellar", "Sci-Fi", 169),
                    new Movie("Inception", "Sci-Fi Thriller", 148),
                    new Movie("The Dark Knight", "Action", 152),
                    new Movie("Oppenheimer", "Drama", 180),
                    new Movie("Dune: Part Two", "Sci-Fi Adventure", 166)));
            LocalDate today = LocalDate.now();
            for (int day = 0; day < 7; day++) {
                int i = 0;
                for (int audi = 1; audi <= config.getAudis(); audi++) {
                    for (String time : config.getShowTimes()) {
                        MovieShow s = new MovieShow();
                        s.setMovie(movies.get((day + i) % movies.size()));
                        s.setAudiNumber(audi);
                        s.setShowDate(today.plusDays(day));
                        s.setShowTime(time);
                        showRepo.save(s);
                        i++;
                    }
                }
            }
        }
    }
}
