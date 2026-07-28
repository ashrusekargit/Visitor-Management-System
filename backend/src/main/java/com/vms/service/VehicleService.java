package com.vms.service;

import com.vms.dto.VehicleDto;
import com.vms.entity.Vehicle;
import com.vms.entity.Visitor;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.VehicleRepository;
import com.vms.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VisitorRepository visitorRepository;

    public List<VehicleDto> getAllVehicles() {
        return vehicleRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public VehicleDto getVehicleById(String id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        return mapToDto(vehicle);
    }

    private VehicleDto mapToDto(Vehicle v) {
        String visitorName = null;
        if (v.getVisitorId() != null) {
            visitorName = visitorRepository.findById(v.getVisitorId()).map(Visitor::getFullName).orElse(null);
        }

        return VehicleDto.builder()
                .id(v.getId())
                .vehicleNumber(v.getVehicleNumber())
                .vehicleType(v.getVehicleType())
                .parkingSlot(v.getParkingSlot())
                .driverName(v.getDriverName())
                .visitorId(v.getVisitorId())
                .visitorName(visitorName)
                .entryTime(v.getEntryTime())
                .exitTime(v.getExitTime())
                .status(v.getStatus())
                .build();
    }
}
