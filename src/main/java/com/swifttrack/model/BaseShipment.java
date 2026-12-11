package com.swifttrack.model;

import java.time.LocalDateTime;

public abstract class BaseShipment {
    private String trackingNumber;
    private LocalDateTime bookingDate;

    protected BaseShipment() {
    }

    protected BaseShipment(String trackingNumber, LocalDateTime bookingDate) {
        this.trackingNumber = trackingNumber;
        this.bookingDate = bookingDate;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public double calculateEstimatedFee(double weightKg) {
        return calculateEstimatedFee(weightKg, false);
    }

    public double calculateEstimatedFee(double weightKg, boolean express) {
        if (Double.isNaN(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0 kg.");
        }
        double fee = 40.0 + (weightKg * 15.0);
        return express ? fee * 1.5 : fee;
    }

    public abstract String getShipmentCategory();
}