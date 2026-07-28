package com.vms.repository;

import com.vms.entity.VisitorCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorCategoryRepository extends MongoRepository<VisitorCategory, String> {
    Optional<VisitorCategory> findByCode(String code);
    List<VisitorCategory> findByActiveTrue();
}
