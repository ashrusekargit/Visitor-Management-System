package com.vms.repository;

import com.vms.entity.Badge;
import com.vms.entity.enums.BadgeStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BadgeRepository extends MongoRepository<Badge, String> {
    Optional<Badge> findByBadgeNumber(String badgeNumber);
    List<Badge> findByStatus(BadgeStatus status);
}
