package com.vms.dto;

import com.vms.entity.enums.VehicleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDto {
    private String id;
    private String vehicleNumber;
    private String vehicleType;
    private String parkingSlot;
    private String driverName;
    private String visitorId;
    private String visitorName;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private VehicleStatus status;
}
