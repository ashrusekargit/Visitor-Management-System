package com.vms.repository;

import com.vms.entity.VisitorPass;
import com.vms.entity.enums.PassStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorPassRepository extends MongoRepository<VisitorPass, String> {
    Optional<VisitorPass> findByPassNumber(String passNumber);
    Optional<VisitorPass> findByVisitorIdAndStatus(String visitorId, PassStatus status);
    List<VisitorPass> findByStatus(PassStatus status);
}
