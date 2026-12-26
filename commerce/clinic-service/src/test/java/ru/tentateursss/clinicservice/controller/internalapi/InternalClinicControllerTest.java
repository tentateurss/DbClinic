package ru.tentateursss.clinicservice.controller.internalapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.clinicservice.config.ClinicSecurityConfig;
import ru.tentateursss.clinicservice.dto.ClinicDto;
import ru.tentateursss.clinicservice.service.ClinicService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = InternalClinicController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "eureka.client.enabled=false"
})
@Import(ClinicSecurityConfig.class)
@WithMockUser(roles = "SERVICE")
class InternalClinicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClinicService clinicService;

    @Test
    void existsByIdReturnsTrue() throws Exception {
        when(clinicService.existsById(1L)).thenReturn(true);

        mockMvc.perform(get("/internal/clinics/{id}/exists", 1L))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(clinicService).existsById(1L);
    }

    @Test
    void existsByIdReturnsFalse() throws Exception {
        when(clinicService.existsById(999L)).thenReturn(false);

        mockMvc.perform(get("/internal/clinics/{id}/exists", 999L))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(clinicService).existsById(999L);
    }

    @Test
    void getClinicSuccess() throws Exception {
        ClinicDto dto = new ClinicDto(1L, "TC-1", "Test Clinic", "Test Street 1",
                "+78008008080", "info@clinic.ru", "123456789012",
                LocalDateTime.of(2026, 1, 1, 10, 0));
        when(clinicService.getClinic(1L)).thenReturn(dto);

        mockMvc.perform(get("/internal/clinics/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.clinicCode").value("TC-1"));

        verify(clinicService).getClinic(1L);
    }

    @Test
    void getClinicThrowsNotFound() throws Exception {
        when(clinicService.getClinic(999L))
                .thenThrow(new NotFoundException("Clinic 999 not found"));

        mockMvc.perform(get("/internal/clinics/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithAnonymousUser
    void internalApiWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/internal/clinics/{id}/exists", 1L))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(clinicService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void internalApiWithoutServiceRole() throws Exception {
        mockMvc.perform(get("/internal/clinics/{id}/exists", 1L))
                .andExpect(status().isForbidden());

        verifyNoInteractions(clinicService);
    }
}
