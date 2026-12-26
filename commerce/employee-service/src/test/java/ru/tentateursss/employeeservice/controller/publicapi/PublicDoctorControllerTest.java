package ru.tentateursss.employeeservice.controller.publicapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

@WebMvcTest(PublicDoctorController.class)
@Import(EmployeeSecurityConfig.class)
class PublicDoctorControllerTest {

    private static final String BASE_URL = "/api/public/doctors";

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
    void getDoctorsByClinicId_withoutAuthorization() throws Exception {
        when(doctorService.getDoctorsByClinicId(
                eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(createDoctorDto())));

        mockMvc.perform(get(BASE_URL + "/clinic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].clinicId").value(1))
                .andExpect(jsonPath("$.content[0].specialization")
                        .value("Surgeon"))
                .andExpect(jsonPath("$.content[0].phone").doesNotExist())
                .andExpect(jsonPath("$.content[0].email").doesNotExist())
                .andExpect(jsonPath("$.content[0].hireDate").doesNotExist())
                .andExpect(jsonPath("$.content[0].licenseNumber").doesNotExist())
                .andExpect(jsonPath("$.content[0].role").doesNotExist());
    }

    @Test
    void getDoctorsByClinicId_emptyPage() throws Exception {
        when(doctorService.getDoctorsByClinicId(
                eq(1L), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get(BASE_URL + "/clinic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getDoctorsByClinicId_clinicNotFound() throws Exception {
        when(doctorService.getDoctorsByClinicId(
                eq(999L), any(Pageable.class)))
                .thenThrow(new NotFoundException("Клиника не найдена"));

        mockMvc.perform(get(BASE_URL + "/clinic/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getDoctorsByClinicId_limitsPageSize() throws Exception {
        when(doctorService.getDoctorsByClinicId(
                eq(1L), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get(BASE_URL + "/clinic/1")
                        .param("page", "0")
                        .param("size", "500"))
                .andExpect(status().isOk());

        verify(doctorService).getDoctorsByClinicId(
                1L,
                PageRequest.of(0, 100, Sort.by("fullName", "id"))
        );
    }

    @Test
    void getDoctorsByClinicId_ignoresUnsafeSorting() throws Exception {
        when(doctorService.getDoctorsByClinicId(
                eq(1L), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get(BASE_URL + "/clinic/1")
                        .param("sort", "phone,desc"))
                .andExpect(status().isOk());

        verify(doctorService).getDoctorsByClinicId(
                1L,
                PageRequest.of(0, 20, Sort.by("fullName", "id"))
        );
    }

    @Test
    void getAllDoctors_publicAccessDenied() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(doctorService);
    }
}