package com.cg.data;

import com.cg.entity.*;
import com.cg.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private BusRepository busRepository;
    @Autowired private ScheduleRepository scheduleRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsers();
        }
        if (busRepository.count() == 0) {
            seedBusesAndSchedules();
        }
    }

    // ✅ USERS
    private void seedUsers() {

        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEmail("admin@busbooking.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setPhone("9999999999");
        admin.setRole(User.Role.ADMIN);

        userRepository.save(admin);

        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john@example.com");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setPhone("9876543210");
        user.setRole(User.Role.USER);

        userRepository.save(user);

        System.out.println("✅ Users seeded");
    }

    // ✅ BUSES + SCHEDULES
    private void seedBusesAndSchedules() {

        Bus b1 = new Bus();
        b1.setBusNumber("DL-01-AB-1234");
        b1.setBusName("Royal Cruiser");
        b1.setBusType(Bus.BusType.VOLVO);
        b1.setTotalSeats(40);
        b1.setAvailableSeats(40);
        b1.setAmenities("WiFi, AC, USB Charging");
        b1.setIsActive(true);
        busRepository.save(b1);

        Bus b2 = new Bus();
        b2.setBusNumber("MH-12-CD-5678");
        b2.setBusName("Swift Express");
        b2.setBusType(Bus.BusType.AC_SLEEPER);
        b2.setTotalSeats(36);
        b2.setAvailableSeats(36);
        b2.setAmenities("AC, Sleeping Berth");
        b2.setIsActive(true);
        busRepository.save(b2);

        LocalDate today = LocalDate.now();

        Schedule s1 = new Schedule();
        s1.setBus(b1);
        s1.setFromCity("Delhi");
        s1.setToCity("Mumbai");
        s1.setTravelDate(today);
        s1.setDepartureTime(LocalTime.parse("06:00"));
        s1.setArrivalTime(LocalTime.parse("18:00"));
        s1.setPrice(1200.0);
        s1.setAvailableSeats(30);
        s1.setBoardingPoint("Delhi Bus Terminal");
        s1.setDroppingPoint("Mumbai Bus Stand");

        scheduleRepository.save(s1);

        System.out.println("✅ Buses and schedules seeded!");
    }
}