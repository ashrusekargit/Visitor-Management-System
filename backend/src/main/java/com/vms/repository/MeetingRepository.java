package com.vms.repository;

import com.vms.entity.Meeting;
import com.vms.entity.enums.MeetingStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MeetingRepository extends MongoRepository<Meeting, String> {
    List<Meeting> findByHostEmployeeId(String hostEmployeeId);
    List<Meeting> findByStatus(MeetingStatus status);
}
