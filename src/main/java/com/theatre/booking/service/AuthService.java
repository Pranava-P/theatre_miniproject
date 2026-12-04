package com.theatre.booking.service;

import com.theatre.booking.dto.LoginResponse;
import com.theatre.booking.entity.Manager;
import com.theatre.booking.exception.UnauthorizedException;
import com.theatre.booking.repository.ManagerRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private static final long SESSION_HOURS = 8;

    private record Session(String email, Instant expires) {}

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final ManagerRepository managerRepository;

    public AuthService(ManagerRepository managerRepository) { this.managerRepository = managerRepository; }

    public String hash(String rawPassword) { return encoder.encode(rawPassword); }

    public LoginResponse login(String email, String password) {
        Manager m = managerRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!encoder.matches(password, m.getPasswordHash()))
            throw new UnauthorizedException("Invalid email or password");
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Session(m.getEmail(), Instant.now().plusSeconds(SESSION_HOURS * 3600)));
        return new LoginResponse(token, m.getEmail());
    }

    public void validate(String token) {
        Session s = sessions.get(token);
        if (s == null || s.expires().isBefore(Instant.now())) {
            sessions.remove(token);
            throw new UnauthorizedException("Session expired. Please log in again");
        }
    }

    public void logout(String token) { sessions.remove(token); }
}
