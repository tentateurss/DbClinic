package ru.tentateursss.employeeservice.config;

import feign.RequestInterceptor;
import feign.auth.BasicAuthRequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class ClinicFeignConfig {

    @Bean
    public RequestInterceptor clinicAuthInterceptor(
            @Value("${clients.clinic.username}") String username,
            @Value("${clients.clinic.password}") String password)
    {
         return new BasicAuthRequestInterceptor(username, password);
    }
}
