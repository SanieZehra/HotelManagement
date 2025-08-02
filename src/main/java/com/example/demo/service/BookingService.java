package com.example.demo.service;

import com.example.demo.model.Booking;
import com.example.demo.model.Room;
import com.example.demo.model.User;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.RoomRepository;
import com.example.demo.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;
    

    public Booking bookRoom(Long userId, Long roomId, LocalDate checkIn, LocalDate checkOut, String paymentMethod) {
    if (!checkOut.isAfter(checkIn)) {
        throw new RuntimeException("Check-out must be after check-in");
    }

    User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

    Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new RuntimeException("Room not found"));

    // Check room availability
    boolean isAvailable = bookingRepository
            .findConflictingBookings(roomId, checkIn, checkOut)
            .isEmpty();

    if (!isAvailable) {
        throw new RuntimeException("Room is not available for selected dates.");
    }

    long days = ChronoUnit.DAYS.between(checkIn, checkOut);
    if (days <= 0) {
        throw new RuntimeException("Booking must be at least for one night.");
    }

    // Apply discount if available
    double rate = room.getRatePerNight();
    Double discount = room.getDiscount();
    double appliedDiscount = (discount != null) ? discount : 0.0;
    double total = days * (rate - appliedDiscount);

    if (total < 0) {
        throw new RuntimeException("Calculated total amount is invalid.");
    }

    // Handle payment
    if (paymentMethod.equalsIgnoreCase("ACCOUNT")) {
        if (user.getAccountBalance() < total) {
            throw new RuntimeException("Insufficient account balance.");
        }
        user.setAccountBalance(user.getAccountBalance() - total);
        userRepository.save(user);
    } else if (paymentMethod.equalsIgnoreCase("CARD")) {
        // Simulate successful card payment
        System.out.println("Card payment processed.");
    } else {
        throw new RuntimeException("Invalid payment method.");
    }

    // Save booking
    Booking booking = new Booking();
    booking.setUser(user);
    booking.setRoom(room);
    booking.setCheckIn(checkIn);
    booking.setCheckOut(checkOut);
    booking.setPaymentMethod(paymentMethod);
    booking.setTotalAmount(total);

    Booking savedBooking = bookingRepository.save(booking);

    // 🔁 Mark room as unavailable after booking
    room.setAvailable(false);
    roomRepository.save(room);

    return savedBooking;
}

    public List<Booking> findByUser(Long userId) {
        return bookingRepository.findByUser_UserId(userId);
    }
    
    public void releaseExpiredBookings() {
        LocalDate today = LocalDate.now();
        List<Booking> expiredBookings = bookingRepository.findByCheckOutBefore(today);

        for (Booking booking : expiredBookings) {
            Room room = booking.getRoom();
            if (!room.isAvailable()) {
                room.setAvailable(true);
                roomRepository.save(room);
            }
        }
    }

}
