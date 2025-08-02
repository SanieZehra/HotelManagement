package com.example.demo.controller;

import com.example.demo.model.Room;
import com.example.demo.service.RoomService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "Room Management", description = "APIs for managing hotel rooms.")
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;
    
    @Operation(
            summary = "Add a new room",
            description = "Allows admins to create a new room with all details like type, rate, and availability."
        )
    @PostMapping
    public Room addRoom(@RequestBody Room room) {
        return roomService.addRoom(room);
    }
    @Operation(
            summary = "Update a room",
            description = "Allows admins update room with all details like type, rate, and availability."
        )
    @PutMapping("/{id}")
    public Room updateRoom(@PathVariable Long id, @RequestBody Room room) {
        return roomService.updateRoom(id, room);
    }
    @Operation(
            summary = "Delete a room",
            description = "Allows admins to delete a room."
        )
    @DeleteMapping("/{id}")
    public void deleteRoom(@PathVariable("id") Long id) {
        roomService.deleteRoom(id);
    }
    @Operation(
            summary = "Get all rooms",
            description = "Allows admins to fetch rooms list."
        )
    @GetMapping
    public List<Room> getRooms() {
        return roomService.getAllRooms();
    }
    @Operation(
            summary = "Check for available rooms as per your dates!",
            description = "Allows admins to fetch rooms list."
        )
    @GetMapping("/available")
    public ResponseEntity<List<Room>> getAvailableRooms(
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {

        List<Room> availableRooms = roomService.findAvailableRooms(checkIn, checkOut);
        return ResponseEntity.ok(availableRooms);
    }
    

}
