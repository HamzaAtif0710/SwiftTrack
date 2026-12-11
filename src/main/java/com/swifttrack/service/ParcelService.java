package com.swifttrack.service;

import com.swifttrack.model.Parcel;
import java.util.List;
import java.util.Map;

public interface ParcelService {
    Parcel bookParcel(String senderName, String receiverName, String receiverAddress, double weight);
    Parcel findByTrackingNumber(String trackingNumber);
    List<Parcel> getAllParcels();
    void updateStatus(Long id, String status);
    Map<String, Long> getStatusCounts();
}