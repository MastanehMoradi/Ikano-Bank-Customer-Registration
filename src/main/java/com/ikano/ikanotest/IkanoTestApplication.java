package com.ikano.ikanotest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("com.ikano.ikanotest.domain.model.entity")
@EnableJpaRepositories("com.ikano.ikanotest.domain.repository")
public class IkanoTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(IkanoTestApplication.class, args);
    }

}
