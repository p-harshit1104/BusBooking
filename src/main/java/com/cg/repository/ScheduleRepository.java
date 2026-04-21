package com.cg.repository;

import com.cg.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s WHERE " +
           "LOWER(s.fromCity) = LOWER(:fromCity) AND " +
           "LOWER(s.toCity) = LOWER(:toCity) AND " +
           "s.travelDate = :travelDate AND " +
           "s.availableSeats >= :seats")
    List<Schedule> searchSchedules(
        @Param("fromCity") String fromCity,
        @Param("toCity") String toCity,
        @Param("travelDate") LocalDate travelDate,
        @Param("seats") Integer seats
    );

    List<Schedule> findByFromCityIgnoreCaseAndToCityIgnoreCaseAndTravelDate(
        String fromCity, String toCity, LocalDate travelDate
    );

    List<Schedule> findByTravelDateGreaterThanEqual(LocalDate date);
}