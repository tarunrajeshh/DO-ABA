package com.example.roombooking;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("bookings")
public class Booking {
    @Id private String id;
    private String reference,roomId,roomName,email,status;
    private List<String> seats;
    private BigDecimal total;
    private Instant createdAt=Instant.now();
    public Booking() {}
    public Booking(String reference,String roomId,String roomName,String email,List<String> seats,BigDecimal total){this.reference=reference;this.roomId=roomId;this.roomName=roomName;this.email=email;this.seats=seats;this.total=total;this.status="CONFIRMED";this.createdAt=Instant.now();}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getReference(){return reference;} public void setReference(String v){reference=v;}
    public String getRoomId(){return roomId;} public void setRoomId(String v){roomId=v;}
    public String getRoomName(){return roomName;} public void setRoomName(String v){roomName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public List<String> getSeats(){return seats;} public void setSeats(List<String> v){seats=v;}
    public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
