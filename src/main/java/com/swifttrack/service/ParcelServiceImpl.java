package com.swifttrack.service;

import com.swifttrack.exception.ParcelNotFoundException;
import com.swifttrack.model.Parcel;
import com.swifttrack.model.ShipmentStatus;
import com.swifttrack.repository.ParcelRepository;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ParcelServiceImpl implements ParcelService {

    private final ParcelRepository parcelRepository;

    public ParcelServiceImpl(ParcelRepository parcelRepository) {
        this.parcelRepository = parcelRepository;
    }

    @Override
    public Parcel bookParcel(String senderName, String receiverName, String receiverAddress, double weight) {
        if (senderName == null || senderName.isBlank()
                || receiverName == null || receiverName.isBlank()
                || receiverAddress == null || receiverAddress.isBlank()) {
            throw new IllegalArgumentException("Sender name, receiver name, and receiver address are required.");
        }
        if (Double.isNaN(weight) || weight <= 0) {
            throw new IllegalArgumentException("Parcel weight must be greater than 0 kg.");
        }

        String trackingNumber = "ST" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        Parcel parcel = new Parcel();
        parcel.setTrackingNumber(trackingNumber);
        parcel.setSenderName(senderName.trim());
        parcel.setReceiverName(receiverName.trim());
        parcel.setReceiverAddress(receiverAddress.trim());
        parcel.setWeight(weight);
        parcel.setStatus(ShipmentStatus.BOOKED.name());

        return parcelRepository.save(parcel);
    }

    @Override
    public Parcel findByTrackingNumber(String trackingNumber) {
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException("Please enter a valid Tracking ID.");
        }
        String normalized = trackingNumber.trim().toUpperCase();
        Optional<Parcel> found = parcelRepository.findByTrackingNumber(normalized);
        if (found.isEmpty()) {
            throw new ParcelNotFoundException(normalized);
        }
        return found.get();
    }

    @Override
    public List<Parcel> getAllParcels() {
        return parcelRepository.findAll();
    }

    @Override
    public void updateStatus(Long id, String status) {
        ShipmentStatus validStatus = ShipmentStatus.fromString(status);
        Optional<Parcel> found = parcelRepository.findById(id);
        if (found.isEmpty()) {
            throw new IllegalArgumentException("Parcel not found with ID: " + id);
        }
        Parcel parcel = found.get();
        parcel.setStatus(validStatus.name());
        parcelRepository.save(parcel);
    }

    @Override
    public Map<String, Long> getStatusCounts() {
        Map<ShipmentStatus, Long> counts = new EnumMap<>(ShipmentStatus.class);
        for (ShipmentStatus status : ShipmentStatus.values()) {
            counts.put(status, 0L);
        }
        for (Parcel parcel : parcelRepository.findAll()) {
            String rawStatus = parcel.getStatus();
            if (rawStatus == null || rawStatus.isBlank()) {
                continue;
            }
            try {
                ShipmentStatus status = ShipmentStatus.fromString(rawStatus);
                counts.put(status, counts.get(status) + 1);
            } catch (IllegalArgumentException ignored) {
                // Keep summary resilient if a legacy status string exists
            }
        }
        Map<String, Long> orderedCounts = new LinkedHashMap<>();
        counts.forEach((key, value) -> orderedCounts.put(key.name(), value));
        return orderedCounts;
    }
}