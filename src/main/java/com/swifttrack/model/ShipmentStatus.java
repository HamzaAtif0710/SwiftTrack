package com.swifttrack.model;

public enum ShipmentStatus {
    BOOKED("Stage I — Booked"),
    PICKED_UP("Stage I — Picked Up"),
    IN_TRANSIT("Stage II — In Transit"),
    OUT_FOR_DELIVERY("Stage III — Out for Delivery"),
    DELIVERED("Stage III — Delivered");

    private final String stageLabel;

    ShipmentStatus(String stageLabel) {
        this.stageLabel = stageLabel;
    }

    public String getStageLabel() {
        return stageLabel;
    }

    public ShipmentStatus nextStatus() {
        return switch (this) {
            case BOOKED -> PICKED_UP;
            case PICKED_UP -> IN_TRANSIT;
            case IN_TRANSIT -> OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY, DELIVERED -> DELIVERED;
        };
    }

    public static ShipmentStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Shipment status cannot be empty.");
        }
        return ShipmentStatus.valueOf(value.trim().toUpperCase());
    }
}