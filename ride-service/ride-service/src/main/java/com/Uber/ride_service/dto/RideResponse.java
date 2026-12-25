package com.Uber.ride_service.dto;

import com.Uber.ride_service.model.RideStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RideResponse {

    private String id;
    private String riderId;
    private String driverId;
    private double pickupLatitude;
    private double pickupLongitude;
    private String pickupAddress;
    private String dropAddress;
    private double dropLatitude;
    private double dropLongitude;
    private RideStatus status;
    private double estimatedFare;
    private double actualFare;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public RideResponse(String id, String riderId, double pickupLatitude, double pickupLongitude,
                        String pickupAddress, String dropAddress, double dropLatitude,
                        double dropLongitude, RideStatus status, double estimatedFare) {
        this.id = id;
        this.riderId = riderId;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.pickupAddress = pickupAddress;
        this.dropAddress = dropAddress;
        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;
        this.status = status;
        this.estimatedFare = estimatedFare;
    }
}
