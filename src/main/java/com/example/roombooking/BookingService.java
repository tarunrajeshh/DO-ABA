package com.example.roombooking;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {
    private final RoomRepository rooms; private final BookingRepository bookings; private final MongoTemplate mongo;
    public BookingService(RoomRepository rooms,BookingRepository bookings,MongoTemplate mongo){this.rooms=rooms;this.bookings=bookings;this.mongo=mongo;}
    public Booking book(String roomId,String email,List<String> requested){
        if(requested==null||requested.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose at least one seat");
        List<String> seats=requested.stream().distinct().toList(); if(seats.size()!=requested.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Duplicate seat selected");
        Room room=rooms.findById(roomId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Room not found"));
        for(String seat:seats) if(!seat.matches("[A-Z]+[1-9][0-9]*")||Integer.parseInt(seat.replaceAll("\\D", ""))>room.getCapacity()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid seat: "+seat);
        Query q=Query.query(Criteria.where("_id").is(roomId).and("bookedSeats").nin(seats));
        Update u=new Update().addToSet("bookedSeats").each(seats);
        Room changed=mongo.findAndModify(q,u,FindAndModifyOptions.options().returnNew(true),Room.class);
        if(changed==null) throw new ResponseStatusException(HttpStatus.CONFLICT,"One or more seats were just booked. Please refresh.");
        try { return bookings.save(new Booking("RB-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(),roomId,room.getName(),email,seats,room.getPricePerSeat().multiply(BigDecimal.valueOf(seats.size())))); }
        catch(RuntimeException e){mongo.updateFirst(Query.query(Criteria.where("_id").is(roomId)),new Update().pullAll("bookedSeats",seats.toArray()),Room.class);throw e;}
    }
    public Booking cancel(String reference,String email){
        Booking b=bookings.findByReference(reference).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Booking not found"));
        if(!b.getEmail().equalsIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not your booking");
        if(!"CONFIRMED".equals(b.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Booking already cancelled");
        Query activeBooking=Query.query(Criteria.where("reference").is(reference).and("email").is(b.getEmail()).and("status").is("CONFIRMED"));
        Booking cancelled=mongo.findAndModify(activeBooking,new Update().set("status","CANCELLED"),FindAndModifyOptions.options().returnNew(true),Booking.class);
        if(cancelled==null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Booking already cancelled");
        mongo.updateFirst(Query.query(Criteria.where("_id").is(b.getRoomId())),new Update().pullAll("bookedSeats",b.getSeats().toArray()),Room.class);
        return cancelled;
    }
}
