package ru.tentateursss.employeeservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.tentateursss.employeeservice.config.ClinicFeignConfig;

@FeignClient(
        name = "clinic-service",
        configuration = ClinicFeignConfig.class
)
public interface ClinicClient {

    @GetMapping("/internal/clinics/{clinicId}/exists")
    boolean existsById(@PathVariable("clinicId") Long clinicId);
}
