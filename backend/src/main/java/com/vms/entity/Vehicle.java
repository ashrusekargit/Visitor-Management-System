package com.vms.entity;

import com.vms.entity.enums.VehicleStatus;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "vehicles")
public class Vehicle {
    @Id
    private String id;

    @Indexed
    private String vehicleNumber;
    private String vehicleType; // e.g. Car, Bike, Truck
    private String parkingSlot;
    private String driverName;
    private String visitorId;

    private LocalDateTime entryTime;
    private LocalDateTime exitTime;

    @Builder.Default
    private VehicleStatus status = VehicleStatus.PARKED;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
