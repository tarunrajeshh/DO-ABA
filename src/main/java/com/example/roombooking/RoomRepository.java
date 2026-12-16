package com.example.roombooking;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface RoomRepository extends MongoRepository<Room,String> {}
