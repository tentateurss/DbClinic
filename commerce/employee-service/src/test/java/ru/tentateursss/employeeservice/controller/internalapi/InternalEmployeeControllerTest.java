package ru.tentateursss.employeeservice.controller.internalapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.employeeservice.client.ClinicClient;
import ru.tentateursss.employeeservice.config.EmployeeSecurityConfig;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.enums.EmployeeRole;
import ru.tentateursss.employeeservice.service.EmployeeService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.time.LocalDate;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InternalEmployeeController.class)
@Import(EmployeeSecurityConfig.class)
class InternalEmployeeControllerTest {

    private static final String BASE_URL = "/internal/employees";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private ClinicClient clinicClient;

    @Test
    @WithMockUser(roles = "SERVICE")
    void getEmployeeById_success() throws Exception {
        EmployeeDto dto = new EmployeeDto(
                1L,
                "Ivanov Ivan Ivanovich",
                "+79001112233",
                "doctor@example.com",
                LocalDate.of(2025, 1, 15),
                EmployeeRole.DOCTOR,
                1L,
                "Surgeon",
                "LIC-001"
        );

        when(employeeService.getEmployeeById(1L))
                .thenReturn(dto);

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.clinicId").value(1));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void getEmployeeById_notFound() throws Exception {
        when(employeeService.getEmployeeById(999L))
                .thenThrow(new NotFoundException("Сотрудник не найден"));

        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsById_returnsTrue() throws Exception {
        when(employeeService.existsById(1L))
                .thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsById_returnsFalse() throws Exception {
        when(employeeService.existsById(999L))
                .thenReturn(false);

        mockMvc.perform(get(BASE_URL + "/999/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsByClinicId_returnsTrue() throws Exception {
        when(employeeService.existsByClinicId(1L))
                .thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/clinic/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsByClinicId_returnsFalse() throws Exception {
        when(employeeService.existsByClinicId(999L))
                .thenReturn(false);

        mockMvc.perform(get(BASE_URL + "/clinic/999/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void internalApi_unauthorized() throws Exception {
        mockMvc.perform(get(BASE_URL + "/1/exists"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(employeeService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void internalApi_adminForbidden() throws Exception {
        mockMvc.perform(get(BASE_URL + "/1/exists"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void internalApi_userForbidden() throws Exception {
        mockMvc.perform(get(BASE_URL + "/1/exists"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }
}