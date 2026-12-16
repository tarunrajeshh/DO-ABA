package com.example.roombooking;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final BookingService bookingService;
    private final AuthService auth;

    public ApiController(RoomRepository rooms, BookingRepository bookings, BookingService bookingService, AuthService auth) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.bookingService = bookingService;
        this.auth = auth;
    }

    @GetMapping("/rooms") List<Room> rooms() { return rooms.findAll(); }
    @GetMapping("/rooms/{id}") Room room(@PathVariable String id) {
        return rooms.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
    }
    @PostMapping("/auth/register") Map<String, Object> register(@RequestBody Map<String, String> data) {
        return auth.register(required(data, "name"), required(data, "email"), required(data, "password"));
    }
    @PostMapping("/auth/login") Map<String, Object> login(@RequestBody Map<String, String> data) {
        return auth.login(required(data, "email"), required(data, "password"));
    }
    @PostMapping("/auth/logout") @ResponseStatus(HttpStatus.NO_CONTENT) void logout(@RequestHeader(value = "X-Auth-Token", required = false) String token) { auth.logout(token); }
    @GetMapping("/auth/me") Map<String, Object> me(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        try {
            UserAccount user = auth.requireUser(token);
            return Map.of("authenticated", true, "name", user.getName(), "email", user.getEmail(), "role", user.getRole());
        } catch (ResponseStatusException e) { return Map.of("authenticated", false); }
    }
    @GetMapping("/bookings") List<Booking> myBookings(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        return bookings.findByEmailOrderByCreatedAtDesc(auth.requireUser(token).getEmail());
    }
    @GetMapping("/admin/bookings") List<Booking> allBookings(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        auth.requireAdmin(token); return bookings.findAll();
    }
    @PostMapping("/bookings") Booking book(@RequestHeader(value = "X-Auth-Token", required = false) String token, @RequestBody Map<String, Object> body) {
        Object raw = body.get("seats");
        if (!(raw instanceof List<?> list)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "seats required");
        return bookingService.book(required(body, "roomId"), auth.requireUser(token).getEmail(), list.stream().map(Object::toString).toList());
    }
    @PostMapping("/bookings/{reference}/cancel") Booking cancel(@PathVariable String reference, @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        return bookingService.cancel(reference, auth.requireUser(token).getEmail());
    }
    @PostMapping("/admin/rooms") Room addRoom(@RequestHeader(value = "X-Auth-Token", required = false) String token, @RequestBody Room room) {
        auth.requireAdmin(token); return rooms.save(room);
    }
    @PutMapping("/admin/rooms/{id}") Room editRoom(@RequestHeader(value = "X-Auth-Token", required = false) String token, @PathVariable String id, @RequestBody Room room) {
        auth.requireAdmin(token);
        if (!rooms.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        room.setId(id); return rooms.save(room);
    }
    @DeleteMapping("/admin/rooms/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteRoom(@RequestHeader(value = "X-Auth-Token", required = false) String token, @PathVariable String id) {
        auth.requireAdmin(token);
        if (!rooms.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        rooms.deleteById(id);
    }
    private String required(Map<String, ?> values, String key) {
        Object value = values.get(key);
        if (value == null || value.toString().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " required");
        return value.toString().trim();
    }
}
