package com.ikano.ikanotest.domain.repository;


import com.ikano.ikanotest.domain.model.entity.registration.RegistrationSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RegistrationRepository extends JpaRepository<RegistrationSessionEntity, UUID> {
}
