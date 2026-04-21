package com.cg.service;

import com.cg.dto.BookingDto;
import com.cg.dto.BookingRequest;
import com.cg.entity.*;
import com.cg.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public BookingDto createBooking(BookingRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Schedule schedule = scheduleRepository.findById(request.getScheduleId())
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        if (schedule.getAvailableSeats() < request.getNumberOfSeats()) {
            throw new RuntimeException("Not enough seats available");
        }

        // Auto-assign seats if not provided
        List<String> seatNumbers = request.getSeatNumbers();
        if (seatNumbers == null || seatNumbers.isEmpty()) {
            seatNumbers = autoAssignSeats(request.getNumberOfSeats(), schedule.getAvailableSeats());
        }

        String bookingRef = generateBookingReference();
        double totalAmount = schedule.getPrice() * request.getNumberOfSeats();

        Booking booking = new Booking();

        booking.setBookingReference(bookingRef);
        booking.setUser(user);
        booking.setSchedule(schedule);
        booking.setNumberOfSeats(request.getNumberOfSeats());
        booking.setSeatNumbers(seatNumbers);
        booking.setTotalAmount(totalAmount);
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setPaymentStatus(Booking.PaymentStatus.PAID);

        schedule.setAvailableSeats(schedule.getAvailableSeats() - request.getNumberOfSeats());
        scheduleRepository.save(schedule);

        Booking saved = bookingRepository.save(booking);
        return mapToDto(saved);
    }

    public List<BookingDto> getUserBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Booking> bookings = bookingRepository.findByUserIdOrderByBookedAtDesc(user.getId());
        return bookings.stream().map(this::mapToDto).toList();
    }

    public BookingDto getBookingByReference(String reference, String userEmail) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized");
        }
        return mapToDto(booking);
    }

    @Transactional
    public BookingDto cancelBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized");
        }
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking already cancelled");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setPaymentStatus(Booking.PaymentStatus.REFUNDED);
        booking.setCancelledAt(LocalDateTime.now());

        Schedule schedule = booking.getSchedule();
        schedule.setAvailableSeats(schedule.getAvailableSeats() + booking.getNumberOfSeats());
        scheduleRepository.save(schedule);

        return mapToDto(bookingRepository.save(booking));
    }

    private List<String> autoAssignSeats(int count, int available) {
        List<String> seats = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            seats.add("S" + i);
        }
        return seats;
    }

    private String generateBookingReference() {
        String ref;
        do {
            ref = "BUS" + System.currentTimeMillis() % 1000000;
        } while (bookingRepository.existsByBookingReference(ref));
        return ref;
    }

    private BookingDto mapToDto(Booking b) {
        BookingDto dto = new BookingDto();
        dto.setId(b.getId());
        dto.setBookingReference(b.getBookingReference());
        dto.setScheduleId(b.getSchedule().getId());
        dto.setNumberOfSeats(b.getNumberOfSeats());
        dto.setSeatNumbers(b.getSeatNumbers());
        dto.setTotalAmount(b.getTotalAmount());
        dto.setStatus(b.getStatus());
        dto.setPaymentStatus(b.getPaymentStatus());
        dto.setBookedAt(b.getBookedAt());

        Schedule s = b.getSchedule();
        dto.setFromCity(s.getFromCity());
        dto.setToCity(s.getToCity());
        dto.setTravelDate(s.getTravelDate());
        dto.setDepartureTime(s.getDepartureTime());
        dto.setArrivalTime(s.getArrivalTime());
        dto.setBusName(s.getBus().getBusName());
        dto.setBusNumber(s.getBus().getBusNumber());
        dto.setBusType(s.getBus().getBusType().name());

        dto.setPassengerName(b.getUser().getFirstName() + " " + b.getUser().getLastName());
        dto.setPassengerEmail(b.getUser().getEmail());
        return dto;
    }
}