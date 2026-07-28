package com.vms.repository;

import com.vms.entity.Visitor;
import com.vms.entity.enums.VisitorStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorRepository extends MongoRepository<Visitor, String> {
    Optional<Visitor> findByVisitorCode(String visitorCode);
    Optional<Visitor> findByInvitationToken(String invitationToken);

    List<Visitor> findByVisitDate(LocalDate visitDate);
    List<Visitor> findByStatus(VisitorStatus status);
    List<Visitor> findByVisitDateAndStatus(LocalDate visitDate, VisitorStatus status);
    List<Visitor> findByHostEmployeeId(String hostEmployeeId);
    List<Visitor> findByHostEmployeeIdAndStatus(String hostEmployeeId, VisitorStatus status);

    @Query("{ 'visitDate': ?0, 'status': { $in: ?1 } }")
    List<Visitor> findByVisitDateAndStatusIn(LocalDate visitDate, List<VisitorStatus> statuses);

    @Query("{ $or: [ { 'fullName': { $regex: ?0, $options: 'i' } }, { 'mobile': { $regex: ?0, $options: 'i' } }, { 'companyName': { $regex: ?0, $options: 'i' } }, { 'purpose': { $regex: ?0, $options: 'i' } } ] }")
    List<Visitor> searchVisitors(String keyword);

    long countByVisitDate(LocalDate date);
    long countByVisitDateAndStatus(LocalDate date, VisitorStatus status);
    long countByStatus(VisitorStatus status);
}
