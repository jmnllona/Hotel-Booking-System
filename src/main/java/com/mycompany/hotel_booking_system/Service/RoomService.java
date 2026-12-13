/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hotel_booking_system.Service;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mycompany.hotel_booking_system.models.Room;

public class RoomService {

    private final Path filePath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Type listType = new TypeToken<List<Room>>() {
    }.getType();
    private List<Room> rooms = new ArrayList<>();

    public RoomService(String fileName) {
        this.filePath = Paths.get(fileName);
        load();
    }

    // Load from file (creates an empty list if the file doesn't exist)
    public void load() {
        if (!Files.exists(filePath)) {
            rooms = new ArrayList<>();
            return;
        }
        try {
            String json = Files.readString(filePath);
            List<Room> loaded = gson.fromJson(json, listType);
            rooms = (loaded != null) ? loaded : new ArrayList<>();
            normalizeStatuses();
        } catch (IOException | RuntimeException e) {   // RuntimeException = bad JSON
            rooms = new ArrayList<>();
            com.mycompany.hotel_booking_system.utils.DataFiles.reportUnreadable(filePath, e);
        }
    }

    // A room is only "Available" or "Maintenance".
    // Old values (Reserved, Occupied, Pending, ...) are turned into "Available" in memory,
    // and the file is cleaned the next time it is saved.
    private void normalizeStatuses() {
        for (Room r : rooms) {
            if (!"Maintenance".equalsIgnoreCase(r.getStatus())) {
                r.setStatus("Available");
            }
        }
    }

    // Save to file
    /**
     * Writes all rooms to the file. Returns false if it failed; in that case the
     * in-memory list is reloaded from disk so the app never shows unsaved changes.
     * Writes to a temp file first so a crash mid-write can't corrupt rooms.json.
     */
    public boolean save() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Path tmp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
            Files.writeString(tmp, gson.toJson(rooms, listType));
            Files.move(tmp, filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save rooms: " + e.getMessage());
            load();   // roll back to what is actually on disk
            return false;
        }
    }

    // CRUD helpers
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    public Optional<Room> findById(int id) {
        return rooms.stream().filter(r -> r.getRoomId() == id).findFirst();
    }

    // every room that can be booked: everything except rooms under maintenance
    // (whether it is free on certain dates is checked by ReservationService.isRoomAvailable)
    public List<Room> getAvailableRooms() {
        return rooms.stream()
                .filter(r -> !"Maintenance".equalsIgnoreCase(r.getStatus()))
                .toList();
    }

    public boolean addRoom(Room room) {
        if (findById(room.getRoomId()).isPresent()) {
            return false; // duplicate id
        }
        rooms.add(room);
        return save();   // false if writing the file failed
    }

    public boolean updateStatus(int id, String newStatus) {
        Optional<Room> room = findById(id);
        if (room.isEmpty()) {
            return false;
        }
        room.get().setStatus(newStatus);
        return save();   // false if writing the file failed
    }

    public boolean updateRoom(Room r) {
        int id = r.getRoomId();
        Optional<Room> room = findById(id);
        if (room.isEmpty()) {
            return false;
        }
        room.get().setRoomType(r.getRoomType());
        room.get().setPrice(r.getPrice());
        room.get().setStatus(r.getStatus());

        return save();   // false if writing the file failed
    }

    public boolean deleteRoom(int id) {
        boolean removed = rooms.removeIf(r -> r.getRoomId() == id);
        return removed && save();   // false if not found or writing failed
    }

    /**
     * Next room number: one higher than any room that exists OR that any
     * reservation (past or present) points at. That way a deleted room's
     * number is never handed out again, so old bookings can't attach
     * themselves to a brand-new room.
     */
    public int generateNextId() {
        int max = 0;
        for (Room r : rooms) {
            max = Math.max(max, r.getRoomId());
        }
        for (com.mycompany.hotel_booking_system.models.Reservation res
                : new ReservationService().getAllReservations()) {
            max = Math.max(max, res.getRoomId());
        }
        return max + 1;
    }

}