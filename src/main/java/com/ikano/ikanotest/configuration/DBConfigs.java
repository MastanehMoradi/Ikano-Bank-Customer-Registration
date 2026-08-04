package com.ikano.ikanotest.configuration;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

@Configuration
public class DBConfigs {

    @Bean
    @Profile("!unit-tests & !local")
    public DataSource persistDataSource() {

        // This is just for test, in real production code we should load credentials from a secret place
        return DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url("jdbc:postgresql://localhost:5432/registration_db")
                .username("postgres") //load from secret managers
                .password("postgres") //load from secret managers
                .build();
    }


    @Bean
    @Profile({"unit-tests", "local"})
    public DataSource persistDataSourceH2() {

        return DataSourceBuilder.create()
                .driverClassName("org.h2.Driver")
                .url("jdbc:h2:mem:registration_db")
                .username("sa")
                .password("")
                .build();
    }


}
