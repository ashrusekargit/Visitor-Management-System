package com.vms.repository;

import com.vms.entity.Vehicle;
import com.vms.entity.enums.VehicleStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends MongoRepository<Vehicle, String> {
    Optional<Vehicle> findByVehicleNumberAndStatus(String vehicleNumber, VehicleStatus status);
    List<Vehicle> findByVisitorId(String visitorId);
    List<Vehicle> findByStatus(VehicleStatus status);
}
