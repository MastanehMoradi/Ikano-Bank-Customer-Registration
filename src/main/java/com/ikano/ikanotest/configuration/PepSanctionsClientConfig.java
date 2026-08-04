package com.ikano.ikanotest.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PepSanctionsClientProperties.class)
public class PepSanctionsClientConfig {

    @Bean
    RestClient pepSanctionsRestClient(
            RestClient.Builder builder,
            PepSanctionsClientProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();

        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());

        RestClient.Builder clientBuilder = builder.clone()
                .baseUrl(properties.baseUrl().toString())
                .requestFactory(requestFactory);

        if (StringUtils.hasText(properties.apiKey())) {
            clientBuilder.defaultHeader("X-API-Key", properties.apiKey());
        }

        return clientBuilder.build();
    }
}
