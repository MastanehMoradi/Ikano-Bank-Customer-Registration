package com.ikano.ikanotest.service;

import com.ikano.ikanotest.api.dto.CustomerDto;
import com.ikano.ikanotest.domain.model.entity.customer.CustomerEntity;
import com.ikano.ikanotest.domain.repository.CustomerRepository;
import com.ikano.ikanotest.mapper.CustomerMapper;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper mapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper mapper) {
        this.customerRepository = customerRepository;
        this.mapper = mapper;
    }

    public CustomerDto getCustomer(long id) {
        Optional<CustomerEntity> customerEntity =  customerRepository.findById(id);
        if(customerEntity.isPresent()){
            return mapper.toDto(customerEntity.get());
        }
        return new CustomerDto();// or null
    }
}
