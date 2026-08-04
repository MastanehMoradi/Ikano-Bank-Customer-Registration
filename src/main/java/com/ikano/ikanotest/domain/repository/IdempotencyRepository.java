package com.ikano.ikanotest.domain.repository;

import com.ikano.ikanotest.domain.model.entity.IdempotencyRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface IdempotencyRepository extends JpaRepository<IdempotencyRecordEntity , UUID> {

    @Query("SELECT i FROM IdempotencyRecordEntity i WHERE i.key= :idempotencyKey")
    Optional<IdempotencyRecordEntity> findByKey(String idempotencyKey);
}
