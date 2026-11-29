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
        } catch (IOException e) {
            e.printStackTrace();
            rooms = new ArrayList<>();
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
    public void save() {
        try {
            Files.writeString(filePath, gson.toJson(rooms, listType));
        } catch (IOException e) {
            e.printStackTrace();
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
        save();
        return true;
    }

    public boolean updateStatus(int id, String newStatus) {
        Optional<Room> room = findById(id);
        if (room.isEmpty()) {
            return false;
        }
        room.get().setStatus(newStatus);
        save();
        return true;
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

        save();
        return true;
    }

    public boolean deleteRoom(int id) {
        boolean removed = rooms.removeIf(r -> r.getRoomId() == id);
        if (removed) {
            save();
        }
        return removed;
    }

    public int generateNextId() {
        int max = 0;
        for (Room r : rooms) {
            max = Math.max(max, r.getRoomId());
        }
        return max + 1;
    }

}