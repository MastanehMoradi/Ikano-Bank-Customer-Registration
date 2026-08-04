package com.ikano.ikanotest.domain.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "idempotency_record")
public class IdempotencyRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String key;

    @Column(name="request_hash")
    private String requestHash;

    @Column(name="response")
    private String response;

    @Column(name="status_code")
    private String statusCode;

    @Column
    private LocalDateTime createdAt;

}
