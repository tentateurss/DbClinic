package ru.tentateursss.employeeservice.controller.adminapi;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.dto.NewEmployeeDto;
import ru.tentateursss.employeeservice.service.EmployeeService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/employees")
public class AdminEmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDto createEmployee(@Valid @RequestBody NewEmployeeDto dto) {
        log.info("Создание сотрудника");
        return employeeService.createEmployee(dto);
    }

    @PutMapping("/{employeeId}")
    public EmployeeDto updateEmployee(@PathVariable Long employeeId, @Valid @RequestBody NewEmployeeDto dto) {
        log.info("Обновление сотрудника с ID: {}", employeeId);
        return employeeService.updateEmployee(employeeId, dto);
    }

    @DeleteMapping("/{employeeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long employeeId) {

        log.info("Удаление сотрудника с ID: {}", employeeId);
        employeeService.deleteEmployee(employeeId);
    }

    @GetMapping
    public Page<EmployeeDto> getAllEmployees(@PageableDefault(size = 20, sort = "fullName") Pageable pageable) {
        return employeeService.getAllEmployees(pageable);
    }

    @GetMapping("/{employeeId}")
    public EmployeeDto getEmployeeById(@PathVariable Long employeeId) {
        return employeeService.getEmployeeById(employeeId);
    }
}
