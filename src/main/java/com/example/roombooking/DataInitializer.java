package com.example.roombooking;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
 @Bean CommandLineRunner seedRooms(RoomRepository rooms,UserRepository users,org.springframework.security.crypto.password.PasswordEncoder encoder){return args->{
  if(rooms.count()==0) rooms.saveAll(List.of(
   new Room("Conference Room A","https://images.unsplash.com/photo-1497366754035-f200968a6e72?auto=format&fit=crop&w=900&q=80","Downtown","Meeting","A bright meeting room for focused collaboration.",24,new BigDecimal("18.00")),
   new Room("Conference Room B","https://images.unsplash.com/photo-1497366811353-6870744d04b2?auto=format&fit=crop&w=900&q=80","Riverside","Meeting","A calm, modern room for team sessions.",18,new BigDecimal("15.00")),
   new Room("Study Room","https://images.unsplash.com/photo-1521587760476-6c12a4b040da?auto=format&fit=crop&w=900&q=80","Central Library","Study","Quiet desks for independent study.",20,new BigDecimal("5.00")),
   new Room("Gaming Room","https://images.unsplash.com/photo-1593305841991-05c297ba4575?auto=format&fit=crop&w=900&q=80","East Wing","Gaming","A relaxed space for friendly matches.",16,new BigDecimal("12.00")),
   new Room("Seminar Hall","https://images.unsplash.com/photo-1505373877841-8d25f7d46678?auto=format&fit=crop&w=900&q=80","Convention Centre","Event","Flexible seating for talks and workshops.",40,new BigDecimal("25.00"))));
  seedUser(users,encoder,"Administrator","admin@roombook.local","admin123","ADMIN");
  seedUser(users,encoder,"Demo Customer One","demo1@roombook.local","RoomlyDemo123!","CUSTOMER");
  seedUser(users,encoder,"Demo Customer Two","demo2@roombook.local","RoomlyDemo456!","CUSTOMER");
 };}
 private void seedUser(UserRepository users,org.springframework.security.crypto.password.PasswordEncoder encoder,String name,String email,String password,String role){
  if(!users.existsByEmailIgnoreCase(email))users.save(new UserAccount(name,email,encoder.encode(password),role));
 }
}
