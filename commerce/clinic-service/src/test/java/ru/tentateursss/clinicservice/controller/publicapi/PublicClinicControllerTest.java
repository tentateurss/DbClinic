package ru.tentateursss.clinicservice.controller.publicapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.clinicservice.config.ClinicSecurityConfig;
import ru.tentateursss.clinicservice.dto.ClinicDto;
import ru.tentateursss.clinicservice.service.ClinicService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = PublicClinicController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "eureka.client.enabled=false"
})
@Import(ClinicSecurityConfig.class)
class PublicClinicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClinicService clinicService;

    private ClinicDto clinicDto;

    @BeforeEach
    void setUp() {
        clinicDto = new ClinicDto(1L, "TC-1", "Test Clinic", "Test Street 1",
                "+78008008080", "info@clinic.ru", "123456789012",
                LocalDateTime.of(2026, 1, 1, 10, 0));
    }

    @Test
    void getClinicByIdSuccess() throws Exception {
        when(clinicService.getClinic(1L)).thenReturn(clinicDto);

        mockMvc.perform(get("/api/public/clinics/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Clinic"))
                .andExpect(jsonPath("$.clinicCode").value("TC-1"));

        verify(clinicService).getClinic(1L);
    }

    @Test
    void getClinicByIdThrowsNotFound() throws Exception {
        when(clinicService.getClinic(999L))
                .thenThrow(new NotFoundException("Clinic 999 not found"));

        mockMvc.perform(get("/api/public/clinics/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllClinicsSuccess() throws Exception {
        PageRequest pageable = PageRequest.of(0, 20, Sort.by("name").ascending());
        when(clinicService.getAllClinics(pageable))
                .thenReturn(new PageImpl<>(List.of(clinicDto), pageable, 1));

        mockMvc.perform(get("/api/public/clinics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Test Clinic"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(clinicService).getAllClinics(pageable);
    }

    @Test
    void getAllClinicsReturnsEmptyList() throws Exception {
        PageRequest pageable = PageRequest.of(0, 20, Sort.by("name").ascending());
        when(clinicService.getAllClinics(pageable)).thenReturn(Page.empty(pageable));

        mockMvc.perform(get("/api/public/clinics").param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0));

        verify(clinicService).getAllClinics(pageable);
    }

    @Test
    void getAllClinicsUsesRequestedPaginationAndSort() throws Exception {
        PageRequest pageable = PageRequest.of(1, 5, Sort.by("name").descending());
        when(clinicService.getAllClinics(pageable)).thenReturn(Page.empty(pageable));

        mockMvc.perform(get("/api/public/clinics")
                        .param("page", "1").param("size", "5").param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(5));

        verify(clinicService).getAllClinics(pageable);
    }
}
