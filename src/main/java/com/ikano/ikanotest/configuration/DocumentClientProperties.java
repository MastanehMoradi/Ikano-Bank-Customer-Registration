package com.ikano.ikanotest.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;

@ConfigurationProperties("clients.document-verification")
public record DocumentClientProperties(
        URI baseUrl,
        Duration connectTimeout,
        Duration readTimeout,
        String apiKey) {
}
