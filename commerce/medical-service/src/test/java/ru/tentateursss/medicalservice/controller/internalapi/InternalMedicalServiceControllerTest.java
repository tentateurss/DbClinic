package ru.tentateursss.medicalservice.controller.internalapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.medicalservice.client.ClinicClient;
import ru.tentateursss.medicalservice.config.MedicalSecurityConfig;
import ru.tentateursss.medicalservice.dto.MedicalServiceInternalDto;
import ru.tentateursss.medicalservice.service.MedicalServiceService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InternalMedicalServiceController.class)
@Import(MedicalSecurityConfig.class)
@WithMockUser(roles = "SERVICE")
class InternalMedicalServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MedicalServiceService medicalServiceService;

    @MockBean
    private ClinicClient clinicClient;

    private MedicalServiceInternalDto internalDto;

    private static final String BASE_URL =
            "/internal/medical-services";

    @BeforeEach
    void setUp() {

        internalDto = new MedicalServiceInternalDto(
                1L,
                1L,
                new BigDecimal("1500.50"),
                30
        );
    }

    // INTERNAL DTO

    @Test
    void getInternalMedicalServiceByIdSuccess() throws Exception {

        when(medicalServiceService.getInternalMedicalServiceById(1L))
                .thenReturn(internalDto);

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.clinicId").value(1))
                .andExpect(jsonPath("$.cost").value(1500.50))
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.title").doesNotExist())
                .andExpect(jsonPath("$.description").doesNotExist());

        verify(medicalServiceService)
                .getInternalMedicalServiceById(1L);
    }

    @Test
    void getInternalMedicalServiceByIdNotFound() throws Exception {

        when(medicalServiceService.getInternalMedicalServiceById(999L))
                .thenThrow(new NotFoundException(
                        "Медицинская услуга не найдена"));

        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound());
    }

    // EXISTS BY ID

    @Test
    void existsByIdTrue() throws Exception {

        when(medicalServiceService.existsById(1L))
                .thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(medicalServiceService).existsById(1L);
    }

    @Test
    void existsByIdFalse() throws Exception {

        when(medicalServiceService.existsById(999L))
                .thenReturn(false);

        mockMvc.perform(get(BASE_URL + "/999/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    // EXISTS BY CLINIC

    @Test
    void existsByClinicIdTrue() throws Exception {

        when(medicalServiceService.existsByClinicId(1L))
                .thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/clinic/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(medicalServiceService).existsByClinicId(1L);
    }

    @Test
    void existsByClinicIdFalse() throws Exception {

        when(medicalServiceService.existsByClinicId(999L))
                .thenReturn(false);

        mockMvc.perform(get(BASE_URL + "/clinic/999/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    // COUNT BY CLINIC

    @Test
    void countByClinicIdSuccess() throws Exception {

        when(medicalServiceService.countByClinicId(1L))
                .thenReturn(3L);

        mockMvc.perform(get(BASE_URL + "/clinic/1/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));

        verify(medicalServiceService).countByClinicId(1L);
    }

    @Test
    void countByClinicIdZero() throws Exception {

        when(medicalServiceService.countByClinicId(999L))
                .thenReturn(0L);

        mockMvc.perform(get(BASE_URL + "/clinic/999/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));
    }

    // SECURITY

    @Test
    @WithAnonymousUser
    void internalApiUnauthorized() throws Exception {

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(medicalServiceService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void internalApiForbiddenForAdmin() throws Exception {

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(medicalServiceService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void internalApiForbiddenForUser() throws Exception {

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(medicalServiceService);
    }
}