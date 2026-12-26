package ru.tentateursss.employeeservice.controller.internalapi;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.service.EmployeeService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/employees")
public class InternalEmployeeController {

    private final EmployeeService employeeService;

    @GetMapping("/{employeeId}")
    public EmployeeDto getEmployeeById(@PathVariable Long employeeId) {

        return employeeService.getEmployeeById(employeeId);
    }

    @GetMapping("/{employeeId}/exists")
    public boolean existsById(@PathVariable Long employeeId) {

        return employeeService.existsById(employeeId);
    }

    @GetMapping("/clinic/{clinicId}/exists")
    public boolean existsByClinicId(@PathVariable Long clinicId) {

        return employeeService.existsByClinicId(clinicId);
    }
}