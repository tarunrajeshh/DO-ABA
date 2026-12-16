package com.example.roombooking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ApiControllerTest {
    @Test void retrievesRoomsAndReturnsNotFoundForUnknownRoom() {
        RoomRepository rooms = mock(RoomRepository.class);
        BookingRepository bookings = mock(BookingRepository.class);
        BookingService bookingService = mock(BookingService.class);
        AuthService auth = mock(AuthService.class);
        Room room = new Room("Study Room", "", "Library", "Study", "", 8, java.math.BigDecimal.TEN);
        when(rooms.findAll()).thenReturn(List.of(room));
        when(rooms.findById("missing")).thenReturn(Optional.empty());
        ApiController controller = new ApiController(rooms, bookings, bookingService, auth);

        assertEquals(List.of(room), controller.rooms());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> controller.room("missing")).getStatusCode().value());
    }

    @Test void requiresSignedInUserForBookingListAndAdminForAdminList() {
        RoomRepository rooms = mock(RoomRepository.class);
        BookingRepository bookings = mock(BookingRepository.class);
        BookingService bookingService = mock(BookingService.class);
        AuthService auth = mock(AuthService.class);
        when(auth.requireUser(null)).thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED));
        when(auth.requireAdmin(null)).thenThrow(new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED));
        ApiController controller = new ApiController(rooms, bookings, bookingService, auth);

        assertEquals(401, assertThrows(ResponseStatusException.class, () -> controller.myBookings(null)).getStatusCode().value());
        assertEquals(401, assertThrows(ResponseStatusException.class, () -> controller.allBookings(null)).getStatusCode().value());
        verifyNoInteractions(bookings);
    }
}
