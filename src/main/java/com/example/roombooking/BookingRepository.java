package com.example.roombooking;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface BookingRepository extends MongoRepository<Booking,String> {
    List<Booking> findByEmailOrderByCreatedAtDesc(String email);
    Optional<Booking> findByReference(String reference);
}
