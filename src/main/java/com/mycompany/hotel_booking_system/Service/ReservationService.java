/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hotel_booking_system.Service;

/**
 *
 * @author jeral
 */


import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mycompany.hotel_booking_system.models.Reservation;

public class ReservationService {

    private static final String DEFAULT_FILE = "data/reservations.json";
    private static final Type LIST_TYPE = new TypeToken<List<Reservation>>(){}.getType();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path filePath;
    private List<Reservation> reservations = new ArrayList<>();

    public ReservationService() {
        this(DEFAULT_FILE);
    }

    public ReservationService(String fileName) {
        this.filePath = Paths.get(fileName);
        load();
    }

    // ---------- JSON ----------

    /** Loads reservations from the JSON file. If the file doesn't exist yet, starts empty. */
    public void load() {
        if (!Files.exists(filePath)) {
            reservations = new ArrayList<>();
            return;
        }
        try {
            String json = Files.readString(filePath, StandardCharsets.UTF_8);
            List<Reservation> loaded = gson.fromJson(json, LIST_TYPE);
            reservations = (loaded != null) ? loaded : new ArrayList<>();
        } catch (IOException | RuntimeException e) {   // RuntimeException = bad JSON
            reservations = new ArrayList<>();
            com.mycompany.hotel_booking_system.utils.DataFiles.reportUnreadable(filePath, e);
        }
    }

    /** Saves the current list of reservations to the JSON file. */
    public boolean save() {
        // temp file first, then swap in: a crash mid-write can't corrupt the real file
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Path tmp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
            Files.writeString(tmp, gson.toJson(reservations, LIST_TYPE), StandardCharsets.UTF_8);
            Files.move(tmp, filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save reservations: " + e.getMessage());
            load();   // roll back to what is actually on disk
            return false;
        }
    }

    /** Reservations that still need the room (not Cancelled or Completed). */
    public List<Reservation> getActiveReservationsForRoom(int roomId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getRoomId() == roomId
                    && !"Cancelled".equalsIgnoreCase(r.getStatus())
                    && !"Completed".equalsIgnoreCase(r.getStatus())) {
                result.add(r);
            }
        }
        return result;
    }

    // ---------- Read ----------

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }

    public Optional<Reservation> getReservationById(int reservationId) {
        return reservations.stream()
                .filter(r -> r.getReservationId() == reservationId)
                .findFirst();
    }

    public List<Reservation> getReservationsByRoomId(int roomId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getRoomId() == roomId) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Reservation> getReservationsByCustomer(String customerName) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getCustomerName().equalsIgnoreCase(customerName)) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Reservation> getReservationsByStatus(String status) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getStatus().equalsIgnoreCase(status)) {
                result.add(r);
            }
        }
        return result;
    }

    // ---------- Create / Update / Delete ----------

    /** Generates the next free reservation ID (max existing + 1). */
    public int generateNextId() {
        int max = 0;
        for (Reservation r : reservations) {
            max = Math.max(max, r.getReservationId());
        }
        return max + 1;
    }

    /** Adds a reservation and saves. Returns false if the ID already exists. */
    public boolean addReservation(Reservation reservation) {
        if (getReservationById(reservation.getReservationId()).isPresent()) {
            return false;
        }
        reservations.add(reservation);
        return save();   // false if writing the file failed
    }

    /** Replaces the reservation with the same ID and saves. Returns false if not found. */
    public boolean updateReservation(Reservation updated) {
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getReservationId() == updated.getReservationId()) {
                reservations.set(i, updated);
                return save();   // false if writing the file failed
            }
        }
        return false;
    }

    public boolean updateStatus(int reservationId, String newStatus) {
        Optional<Reservation> found = getReservationById(reservationId);
        if (found.isEmpty()) {
            return false;
        }
        found.get().setStatus(newStatus);
        return save();   // false if writing the file failed
    }

    public boolean cancelReservation(int reservationId) {
        return updateStatus(reservationId, "Cancelled");
    }

    public boolean deleteReservation(int reservationId) {
        boolean removed = reservations.removeIf(r -> r.getReservationId() == reservationId);
        return removed && save();   // false if not found or writing failed
    }

    // ---------- Availability ----------

    /** Is the room free on these dates? (use when creating a reservation) */
    public boolean isRoomAvailable(int roomId, String checkIn, String checkOut) {
        return isRoomAvailable(roomId, checkIn, checkOut, -1);
    }

    /**
     * Is the room free on these dates?
     * ignoreId = the reservation being edited, so it doesn't conflict with itself
     * (use -1 when creating). Cancelled and Completed reservations don't block the room.
     */
    public boolean isRoomAvailable(int roomId, String checkIn, String checkOut, int ignoreId) {
        LocalDate newIn = LocalDate.parse(checkIn);
        LocalDate newOut = LocalDate.parse(checkOut);

        for (Reservation r : reservations) {
            if (r.getReservationId() == ignoreId) {
                continue;
            }
            if (r.getRoomId() != roomId
                    || r.getStatus().equalsIgnoreCase("Cancelled")
                    || r.getStatus().equalsIgnoreCase("Completed")) {
                continue;
            }
            LocalDate existingIn = LocalDate.parse(r.getCheckIn());
            LocalDate existingOut = LocalDate.parse(r.getCheckOut());

            // Overlap if new starts before existing ends AND new ends after existing starts
            if (newIn.isBefore(existingOut) && newOut.isAfter(existingIn)) {
                return false;
            }
        }
        return true;
    }

    // all reservations for one room
    public List<Reservation> getReservationsByRoom(String roomId) {
        return getAllReservations().stream()
                .filter(r -> String.valueOf(r.getRoomId()).equals(String.valueOf(roomId)))
                .collect(Collectors.toList());
    }

}