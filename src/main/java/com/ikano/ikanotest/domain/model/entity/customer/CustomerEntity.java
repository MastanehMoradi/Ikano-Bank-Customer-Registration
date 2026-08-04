package com.ikano.ikanotest.domain.model.entity.customer;

import com.ikano.ikanotest.domain.enums.CustomerType;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "customer")
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name="customer_type")
    private CustomerType customerType;

    @Column(name="country")
    private String country;

    @Column(name="status")
    private String status;

    //more info if needed
    // if we need different info per customer type,
    // then we can add BusinessCustomerEntity and IndividualCustomerEntity



}
