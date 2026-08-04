package com.ikano.ikanotest.api;

import com.ikano.ikanotest.api.dto.CustomerDto;
import com.ikano.ikanotest.service.CustomerService;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Log4j2
@RequestMapping("/api/customers/")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/{id}")
        public CustomerDto getManualAssessmentDataWrapper(@PathVariable long id) {
            return customerService.getCustomer(id);
        }
}
