package com.vms.repository;

import com.vms.entity.LoginLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoginLogRepository extends MongoRepository<LoginLog, String> {
    List<LoginLog> findByUserEmailOrderByTimestampDesc(String userEmail);
    List<LoginLog> findTop50ByOrderByTimestampDesc();
}
