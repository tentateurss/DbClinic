package ru.tentateursss.employeeservice.controller.adminapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.employeeservice.client.ClinicClient;
import ru.tentateursss.employeeservice.config.EmployeeSecurityConfig;
import ru.tentateursss.employeeservice.dto.EmployeeDto;
import ru.tentateursss.employeeservice.dto.NewEmployeeDto;
import ru.tentateursss.employeeservice.enums.EmployeeRole;
import ru.tentateursss.employeeservice.service.EmployeeService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminEmployeeController.class)
@Import(EmployeeSecurityConfig.class)
class AdminEmployeeControllerTest {

    private static final String BASE_URL = "/api/admin/employees";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private ClinicClient clinicClient;

    private NewEmployeeDto createNewEmployeeDto() {
        return new NewEmployeeDto(
                "Ivanov Ivan Ivanovich",
                "+79001112233",
                "doctor@example.com",
                LocalDate.of(2025, 1, 15),
                EmployeeRole.DOCTOR,
                1L,
                "Surgeon",
                "LIC-001"
        );
    }

    private EmployeeDto createEmployeeDto() {
        return new EmployeeDto(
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
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployee_success() throws Exception {
        NewEmployeeDto dto = createNewEmployeeDto();

        when(employeeService.createEmployee(dto))
                .thenReturn(createEmployeeDto());

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.specialization").value("Surgeon"));

        verify(employeeService).createEmployee(dto);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployee_invalidDto_returnsBadRequest() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateEmployee_success() throws Exception {
        NewEmployeeDto dto = createNewEmployeeDto();

        when(employeeService.updateEmployee(1L, dto))
                .thenReturn(createEmployeeDto());

        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(employeeService).updateEmployee(1L, dto);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteEmployee_success() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteEmployee(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getEmployeeById_success() throws Exception {
        when(employeeService.getEmployeeById(1L))
                .thenReturn(createEmployeeDto());

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("doctor@example.com"))
                .andExpect(jsonPath("$.phone").value("+79001112233"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getEmployeeById_notFound() throws Exception {
        when(employeeService.getEmployeeById(999L))
                .thenThrow(new NotFoundException("Сотрудник не найден"));

        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllEmployees_success() throws Exception {
        when(employeeService.getAllEmployees(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createEmployeeDto())));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getAllEmployees_unauthorized() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(employeeService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllEmployees_forbidden() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }
}