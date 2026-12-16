package com.example.roombooking;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("rooms")
public class Room {
    @Id private String id;
    private String name, image, location, category, description;
    private int capacity;
    private BigDecimal pricePerSeat;
    private List<String> bookedSeats = new ArrayList<>();
    public Room() {}
    public Room(String name,String image,String location,String category,String description,int capacity,BigDecimal pricePerSeat) {
        this.name=name; this.image=image; this.location=location; this.category=category; this.description=description; this.capacity=capacity; this.pricePerSeat=pricePerSeat;
    }
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public int getCapacity(){return capacity;} public void setCapacity(int v){capacity=v;}
    public BigDecimal getPricePerSeat(){return pricePerSeat;} public void setPricePerSeat(BigDecimal v){pricePerSeat=v;}
    public List<String> getBookedSeats(){return bookedSeats;} public void setBookedSeats(List<String> v){bookedSeats=v==null?new ArrayList<>():v;}
    public int getAvailableSeats(){return Math.max(0,capacity-bookedSeats.size());}
}
