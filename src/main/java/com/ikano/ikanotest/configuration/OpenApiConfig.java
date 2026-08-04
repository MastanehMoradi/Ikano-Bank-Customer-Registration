package com.ikano.ikanotest.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Customer Registration API",
                version = "v1",
                description = "State-driven API for registering individual and business customers.",
                contact = @Contact(name = "Registration Service Team"),
                license = @License(name = "Internal use")),
        servers = @Server(
                url = "/",
                description = "Current server"))
public class OpenApiConfig {
}
