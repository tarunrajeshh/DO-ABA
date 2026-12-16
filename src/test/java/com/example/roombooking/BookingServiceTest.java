package com.example.roombooking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.server.ResponseStatusException;

class BookingServiceTest {
    private RoomRepository rooms;
    private BookingRepository bookings;
    private MongoTemplate mongo;
    private BookingService service;

    @BeforeEach void setUp() {
        rooms=mock(RoomRepository.class); bookings=mock(BookingRepository.class); mongo=mock(MongoTemplate.class);
        service=new BookingService(rooms,bookings,mongo);
    }

    @Test void createsBookingAndTotalsSelectedSeats() {
        Room room=new Room("Study Room","","Library","Study","",12,new BigDecimal("5.00"));room.setId("r1");
        when(rooms.findById("r1")).thenReturn(java.util.Optional.of(room));
        when(mongo.findAndModify(any(Query.class),any(Update.class),any(FindAndModifyOptions.class),eq(Room.class))).thenReturn(room);
        when(bookings.save(any(Booking.class))).thenAnswer(i->i.getArgument(0));
        Booking result=service.book("r1","a@example.com",List.of("A1","A2"));
        assertEquals(new BigDecimal("10.00"),result.getTotal());assertEquals(2,result.getSeats().size());assertTrue(result.getReference().startsWith("RB-"));
    }

    @Test void rejectsBookingWhenMongoAtomicSeatClaimFails() {
        Room room=new Room("Study Room","","Library","Study","",12,new BigDecimal("5.00"));
        when(rooms.findById("r1")).thenReturn(java.util.Optional.of(room));
        when(mongo.findAndModify(any(Query.class),any(Update.class),any(FindAndModifyOptions.class),eq(Room.class))).thenReturn(null);
        assertThrows(ResponseStatusException.class,()->service.book("r1","a@example.com",List.of("A1")));
        verify(bookings,never()).save(any());
    }

    @Test void rejectsOutOfRangeSeat() {
        Room room=new Room("Study Room","","Library","Study","",2,new BigDecimal("5.00"));
        when(rooms.findById("r1")).thenReturn(java.util.Optional.of(room));
        assertThrows(ResponseStatusException.class,()->service.book("r1","a@example.com",List.of("A3")));
        verify(mongo,never()).findAndModify(any(),any(),any(),eq(Room.class));
    }

    @Test void cancellationReleasesSeatsForReuse() {
        Booking booking = new Booking("RB-AB12CD34", "r1", "Study Room", "a@example.com", List.of("A1", "A2"), new BigDecimal("10.00"));
        when(bookings.findByReference("RB-AB12CD34")).thenReturn(java.util.Optional.of(booking));
        Booking cancelledBooking = new Booking("RB-AB12CD34", "r1", "Study Room", "a@example.com", List.of("A1", "A2"), new BigDecimal("10.00"));
        cancelledBooking.setStatus("CANCELLED");
        when(mongo.findAndModify(any(Query.class),any(Update.class),any(FindAndModifyOptions.class),eq(Booking.class))).thenReturn(cancelledBooking);
        when(mongo.updateFirst(any(Query.class), any(Update.class), eq(Room.class))).thenReturn(null);

        Booking cancelled = service.cancel("RB-AB12CD34", "a@example.com");

        assertEquals("CANCELLED", cancelled.getStatus());
        verify(bookings, never()).save(any());
        verify(mongo).findAndModify(any(Query.class),any(Update.class),any(FindAndModifyOptions.class),eq(Booking.class));
        verify(mongo).updateFirst(any(Query.class), any(Update.class), eq(Room.class));
    }

    @Test void customerCannotCancelAnotherUsersBooking() {
        Booking booking = new Booking("RB-AB12CD34", "r1", "Study Room", "owner@example.com", List.of("A1"), new BigDecimal("5.00"));
        when(bookings.findByReference("RB-AB12CD34")).thenReturn(java.util.Optional.of(booking));
        assertThrows(ResponseStatusException.class, () -> service.cancel("RB-AB12CD34", "other@example.com"));
        verify(bookings, never()).save(any());
        verifyNoInteractions(mongo);
    }

    @Test void concurrentCancellationDoesNotReleaseSeatTwice() {
        Booking booking = new Booking("RB-AB12CD34", "r1", "Study Room", "a@example.com", List.of("A1"), new BigDecimal("5.00"));
        when(bookings.findByReference("RB-AB12CD34")).thenReturn(java.util.Optional.of(booking));
        when(mongo.findAndModify(any(Query.class),any(Update.class),any(FindAndModifyOptions.class),eq(Booking.class))).thenReturn(null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.cancel("RB-AB12CD34", "a@example.com"));

        assertEquals(409, error.getStatusCode().value());
        verify(mongo, never()).updateFirst(any(Query.class), any(Update.class), eq(Room.class));
    }
}
