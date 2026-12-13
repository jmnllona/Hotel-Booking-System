package com.mycompany.hotel_booking_system.models;

public class Reservation {
    private int reservationId;
    private String customerName;
    private int roomId;
    private String checkIn;
    private String checkOut;
    private double totalPrice;
    private String status;

         public Reservation() {
        this.reservationId = 0;
        this.customerName = "";
        this.roomId = 0;
        this.checkIn = "";
        this.checkOut = "";
        this.totalPrice = 0;
        this.status = "";
    }

    public Reservation(int reservationId, String customerName, int roomId,
                       String checkIn, String checkOut, double totalPrice, String status) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public int getReservationId() {
        return reservationId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getCheckIn() {
        return checkIn;
    }

    public String getCheckOut() {
        return checkOut;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public void setCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }

    public void setCheckOut(String checkOut) {
        this.checkOut = checkOut;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
