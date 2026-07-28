package com.vms.repository;

import com.vms.entity.Blacklist;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlacklistRepository extends MongoRepository<Blacklist, String> {
    Optional<Blacklist> findByIdNumberAndActiveTrue(String idNumber);
    Optional<Blacklist> findByPhoneAndActiveTrue(String phone);
    List<Blacklist> findByActiveTrue();
}
