package com.swifttrack.exception;

public class ParcelNotFoundException extends RuntimeException {

    public ParcelNotFoundException(String trackingNumber) {
        super("Parcel not found with tracking number: " + trackingNumber);
    }
}