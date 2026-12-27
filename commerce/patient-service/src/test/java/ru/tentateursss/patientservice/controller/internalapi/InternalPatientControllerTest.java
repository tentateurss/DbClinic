package ru.tentateursss.patientservice.controller.internalapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.patientservice.client.ClinicClient;
import ru.tentateursss.patientservice.config.PatientSecurityConfig;
import ru.tentateursss.patientservice.dto.PatientInternalDto;
import ru.tentateursss.patientservice.service.PatientService;
import ru.tentateursss.shared.exception.NotFoundException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InternalPatientController.class)
@Import(PatientSecurityConfig.class)
class InternalPatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientService patientService;

    @MockBean
    private ClinicClient clinicClient;

    @Test
    @WithMockUser(roles = "SERVICE")
    void getInternalPatientSuccess() throws Exception {
        when(patientService.getInternalPatientById(1L))
                .thenReturn(new PatientInternalDto(1L, 1L));

        mockMvc.perform(get("/internal/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.clinicId").value(1))
                .andExpect(jsonPath("$.fullName").doesNotExist())
                .andExpect(jsonPath("$.phone").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.birthDate").doesNotExist())
                .andExpect(jsonPath("$.registrationDate").doesNotExist())
                .andExpect(jsonPath("$.medicalCardNumber").doesNotExist())
                .andExpect(jsonPath("$.notes").doesNotExist());

        verify(patientService).getInternalPatientById(1L);
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void getInternalPatientReturnsNotFound() throws Exception {
        when(patientService.getInternalPatientById(999L))
                .thenThrow(new NotFoundException("Пациент не найден"));

        mockMvc.perform(get("/internal/patients/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsByIdReturnsTrue() throws Exception {
        when(patientService.existsById(1L)).thenReturn(true);

        mockMvc.perform(get("/internal/patients/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsByIdReturnsFalse() throws Exception {
        when(patientService.existsById(999L)).thenReturn(false);

        mockMvc.perform(get("/internal/patients/999/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsByClinicIdReturnsTrue() throws Exception {
        when(patientService.existsByClinicId(1L)).thenReturn(true);

        mockMvc.perform(get("/internal/patients/clinic/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void existsByClinicIdReturnsFalse() throws Exception {
        when(patientService.existsByClinicId(999L)).thenReturn(false);

        mockMvc.perform(get("/internal/patients/clinic/999/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void countByClinicIdSuccess() throws Exception {
        when(patientService.countByClinicId(1L)).thenReturn(5L);

        mockMvc.perform(get("/internal/patients/clinic/1/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void countByClinicIdReturnsZero() throws Exception {
        when(patientService.countByClinicId(999L)).thenReturn(0L);

        mockMvc.perform(get("/internal/patients/clinic/999/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));
    }

    @Test
    void anonymousAccessReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/internal/patients/1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(patientService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminAccessReturnsForbidden() throws Exception {
        mockMvc.perform(get("/internal/patients/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(patientService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void userAccessReturnsForbidden() throws Exception {
        mockMvc.perform(get("/internal/patients/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(patientService);
    }
}