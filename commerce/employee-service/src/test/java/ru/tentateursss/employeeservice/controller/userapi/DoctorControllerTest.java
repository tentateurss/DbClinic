package ru.tentateursss.employeeservice.controller.userapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.employeeservice.client.ClinicClient;
import ru.tentateursss.employeeservice.config.EmployeeSecurityConfig;
import ru.tentateursss.employeeservice.dto.DoctorDto;
import ru.tentateursss.employeeservice.service.DoctorService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DoctorController.class)
@Import(EmployeeSecurityConfig.class)
class DoctorControllerTest {

    private static final String BASE_URL = "/api/user/doctors";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DoctorService doctorService;

    @MockBean
    private ClinicClient clinicClient;

    private DoctorDto createDoctorDto() {
        return new DoctorDto(
                1L,
                "Ivanov Ivan Ivanovich",
                1L,
                "Surgeon"
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void getDoctorById_success() throws Exception {
        when(doctorService.getDoctorById(1L))
                .thenReturn(createDoctorDto());

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Ivanov Ivan Ivanovich"))
                .andExpect(jsonPath("$.clinicId").value(1))
                .andExpect(jsonPath("$.specialization").value("Surgeon"))
                .andExpect(jsonPath("$.phone").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.hireDate").doesNotExist())
                .andExpect(jsonPath("$.licenseNumber").doesNotExist())
                .andExpect(jsonPath("$.role").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getDoctorById_notFound() throws Exception {
        when(doctorService.getDoctorById(2L))
                .thenThrow(new NotFoundException("Врач не найден"));

        mockMvc.perform(get(BASE_URL + "/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllDoctors_success() throws Exception {
        when(doctorService.getAllDoctors(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createDoctorDto())));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].email").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getDoctorsByClinicId_success() throws Exception {
        when(doctorService.getDoctorsByClinicId(
                eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createDoctorDto())));

        mockMvc.perform(get(BASE_URL + "/clinic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].clinicId").value(1));

        verify(doctorService).getDoctorsByClinicId(
                eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getDoctorsBySpecialization_success() throws Exception {
        when(doctorService.getDoctorsBySpecialization(
                eq("surgeon"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createDoctorDto())));

        mockMvc.perform(get(BASE_URL + "/specialization")
                        .param("specialization", "surgeon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].specialization")
                        .value("Surgeon"));

        verify(doctorService).getDoctorsBySpecialization(
                eq("surgeon"), any(Pageable.class));
    }

    @Test
    void getAllDoctors_unauthorized() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(doctorService);
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void getAllDoctors_forbidden() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isForbidden());

        verifyNoInteractions(doctorService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllDoctors_adminAllowed() throws Exception {
        when(doctorService.getAllDoctors(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createDoctorDto())));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllDoctors_ignoresUnsafeSortingAndLimitsSize()
            throws Exception {

        when(doctorService.getAllDoctors(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createDoctorDto())));

        mockMvc.perform(get(BASE_URL)
                        .param("sort", "phone,desc")
                        .param("size", "500"))
                .andExpect(status().isOk());

        verify(doctorService).getAllDoctors(
                PageRequest.of(0, 100, Sort.by("fullName", "id"))
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllDoctors_allowsSafeSorting() throws Exception {
        when(doctorService.getAllDoctors(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createDoctorDto())));

        mockMvc.perform(get(BASE_URL)
                        .param("sort", "specialization,desc"))
                .andExpect(status().isOk());

        verify(doctorService).getAllDoctors(
                PageRequest.of(0, 20, Sort.by(
                        Sort.Order.desc("specialization"),
                        Sort.Order.asc("id")
                ))
        );
    }
}