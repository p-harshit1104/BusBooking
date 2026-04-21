package com.cg.repository;

import com.cg.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByBookedAtDesc(Long userId);

    Optional<Booking> findByBookingReference(String bookingReference);

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status = :status ORDER BY b.bookedAt DESC")
    List<Booking> findByUserIdAndStatus(
        @Param("userId") Long userId,
        @Param("status") Booking.BookingStatus status
    );

    List<Booking> findByScheduleIdOrderByBookedAtDesc(Long scheduleId);

    boolean existsByBookingReference(String bookingReference);
}