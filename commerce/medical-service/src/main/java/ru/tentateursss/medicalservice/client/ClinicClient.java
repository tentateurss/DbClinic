package ru.tentateursss.medicalservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.tentateursss.medicalservice.config.ClinicFeignConfig;

@FeignClient(
        name = "clinic-service",
        configuration = ClinicFeignConfig.class
)
public interface ClinicClient {

    @GetMapping("/internal/clinics/{clinicId}/exists")
    boolean existsById(@PathVariable("clinicId") Long clinicId);
}