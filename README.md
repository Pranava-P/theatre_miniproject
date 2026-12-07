Live Demo Link:https://theatreminiproject-production.up.railway.app/login.html


LOGIN PAGE:
<img width="1917" height="1025" alt="Screenshot 2026-12-04 131018" src="https://github.com/user-attachments/assets/c7a16b9a-dd9f-4e96-9fc2-8a953986953d" />
SHOW BOOKING:
<img width="1521" height="906" alt="Screenshot 2026-12-04 130856" src="https://github.com/user-attachments/assets/ed908823-f5ad-4e82-a5a3-69e3c94dd0a2" />
ALL SHOWS:
<img width="1917" height="993" alt="Screenshot 2026-12-04 131151" src="https://github.com/user-attachments/assets/d1950421-9ccf-4602-a76a-2c7ca1e3a990" />
REPORTS:
<img width="1901" height="615" alt="Screenshot 2026-12-04 131700" src="https://github.com/user-attachments/assets/2d4df369-4245-4cf5-aacd-59c519dfedfc" />



# Theatre Ticket Booking Management System

Spring Boot 3 (Java 17+) • Spring Data JPA • MySQL 8 • Bootstrap 5 frontend served by Spring Boot.
Layers: Controller → Service → Repository → MySQL.

## Features
- Manager login (email + password, BCrypt-hashed, token session of 8 hours)
- 5 fixed movies, 3 audis, 3 shows per day (10:30, 14:30, 19:00), 100 seats per show
- Seat types: Base ₹200, Silver ₹300, Gold ₹500, Elite ₹700 (price set by the backend)
- Add / edit / delete bookings (auto-increment Booking ID), seat availability checked on every booking
- Add / delete movie shows (a show with bookings cannot be deleted)
- Reports by date, by movie (dropdown), by customer (dropdown)

## Quick start
1. Install JDK 17 or newer and MySQL 8. Make sure MySQL is running.
2. **If you used the earlier version of this project, run once in MySQL:** `DROP DATABASE theatre_booking_db;`
3. Edit `src/main/resources/application.properties`: set `spring.datasource.username` and `spring.datasource.password`.
4. STS: File → Import → Maven → Existing Maven Projects → select the extracted folder → Finish.
5. Right-click `TheatreBookingApplication.java` → Run As → Spring Boot App.
6. Open http://localhost:8080/ and log in.

The database, tables, 5 movies, the manager account and 7 days of shows (9 per day) are created automatically on the first run.

**Default manager login:** `manager@theatre.com` / `Manager@123`
(change `manager.email` / `manager.password` in `application.properties` BEFORE the first run; later changes do not alter an existing account).

Optional sample bookings: run `database/sample_data.sql` once, after the first start.

## API (base `/api/v1`) – all endpoints except login need header `Authorization: Bearer <token>`
| Method | URL | Purpose | Status |
|---|---|---|---|
| POST | /auth/login | Login `{ "email", "password" }` → `{ "token", "email" }` | 200, 400, 401 |
| POST | /auth/logout | Invalidate token | 204 |
| GET | /config | Show times, audis, seat types and prices | 200 |
| GET | /movies | The 5 movies | 200 |
| GET | /shows?movieId=&date= | Shows with availability (filters optional) | 200 |
| POST | /shows | Add show `{movieId, audiNumber, showDate, showTime}` | 201, 400, 409 |
| DELETE | /shows/{id} | Delete show | 204, 404, 409 |
| POST | /theatre-bookings | Add booking `{customerName, showId, seatType, seatsBooked}` | 201, 400, 409 |
| GET | /theatre-bookings | All bookings | 200 |
| GET | /theatre-bookings/{id} | One booking | 200, 404 |
| PUT | /theatre-bookings/{id} | Update booking | 200, 400, 404, 409 |
| DELETE | /theatre-bookings/{id} | Cancel booking | 204, 404 |
| GET | /theatre-bookings/customers | Distinct customer names (dropdown) | 200 |
| GET | /theatre-bookings/reports/date?showDate=2026-12-15 | Report by date | 200 |
| GET | /theatre-bookings/reports/movie?movieName=Interstellar | Report by movie | 200 |
| GET | /theatre-bookings/reports/customer?customerName=Rahul Sharma | Report by customer | 200 |

Errors look like `{ "timestamp": "...", "status": 409, "error": "Conflict", "message": "Only 3 seat(s) left for this show" }`.
Postman: first POST `/api/v1/auth/login`, copy the token, then use Authorization → Bearer Token on other requests.

## Common errors
| Problem | Fix |
|---|---|
| Access denied for user | Wrong MySQL username/password in `application.properties` |
| Communications link failure | MySQL is not running (start the MySQL80 service) |
| Unknown column / Field doesn't have a default value | Old database from the earlier version: `DROP DATABASE theatre_booking_db;` and restart |
| Port 8080 in use | Set `server.port=8081` |
| Login says invalid | Use the credentials in `application.properties` (account made on first run only) |
| Redirected to login after restart | Sessions are kept in memory; log in again |
