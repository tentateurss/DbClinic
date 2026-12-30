package ru.tentateursss.medicalservice.controller.adminapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.medicalservice.client.ClinicClient;
import ru.tentateursss.medicalservice.config.MedicalSecurityConfig;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.dto.NewMedicalServiceDto;
import ru.tentateursss.medicalservice.service.MedicalServiceService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminMedicalServiceController.class)
@Import(MedicalSecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class AdminMedicalServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MedicalServiceService medicalServiceService;

    @MockBean
    private ClinicClient clinicClient;

    private MedicalServiceDto medicalServiceDto;
    private NewMedicalServiceDto newMedicalServiceDto;

    private static final String BASE_URL =
            "/api/admin/medical-services";

    @BeforeEach
    void setUp() {

        medicalServiceDto = new MedicalServiceDto(
                1L,
                "Therapist consultation",
                "Primary consultation",
                new BigDecimal("1500.50"),
                30,
                1L
        );

        newMedicalServiceDto = new NewMedicalServiceDto(
                "Therapist consultation",
                "Primary consultation",
                new BigDecimal("1500.50"),
                30,
                1L
        );
    }

    // CREATE

    @Test
    void createMedicalServiceSuccess() throws Exception {

        when(medicalServiceService.createMedicalService(
                any(NewMedicalServiceDto.class)))
                .thenReturn(medicalServiceDto);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                newMedicalServiceDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Therapist consultation"))
                .andExpect(jsonPath("$.description")
                        .value("Primary consultation"))
                .andExpect(jsonPath("$.cost").value(1500.50))
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.clinicId").value(1));

        verify(medicalServiceService)
                .createMedicalService(newMedicalServiceDto);
    }

    // UPDATE

    @Test
    void updateMedicalServiceSuccess() throws Exception {

        when(medicalServiceService.updateMedicalService(
                eq(1L), any(NewMedicalServiceDto.class)))
                .thenReturn(medicalServiceDto);

        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                newMedicalServiceDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cost").value(1500.50));

        verify(medicalServiceService)
                .updateMedicalService(1L, newMedicalServiceDto);
    }

    @Test
    void updateMedicalServiceNotFound() throws Exception {

        when(medicalServiceService.updateMedicalService(
                eq(999L), any(NewMedicalServiceDto.class)))
                .thenThrow(new NotFoundException(
                        "Медицинская услуга не найдена"));

        mockMvc.perform(put(BASE_URL + "/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                newMedicalServiceDto)))
                .andExpect(status().isNotFound());
    }

    // DELETE

    @Test
    void deleteMedicalServiceSuccess() throws Exception {

        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(medicalServiceService).deleteMedicalService(1L);
    }

    @Test
    void deleteMedicalServiceNotFound() throws Exception {

        doThrow(new NotFoundException(
                "Медицинская услуга не найдена"))
                .when(medicalServiceService)
                .deleteMedicalService(999L);

        mockMvc.perform(delete(BASE_URL + "/999"))
                .andExpect(status().isNotFound());
    }

    // VALIDATION

    @Test
    void createMedicalServiceBlankTitle() throws Exception {

        NewMedicalServiceDto invalidDto = new NewMedicalServiceDto(
                "",
                "Description",
                new BigDecimal("1500.50"),
                30,
                1L
        );

        assertInvalidDto(invalidDto);
    }

    @Test
    void createMedicalServiceNegativeCost() throws Exception {

        NewMedicalServiceDto invalidDto = new NewMedicalServiceDto(
                "Consultation",
                "Description",
                new BigDecimal("-100"),
                30,
                1L
        );

        assertInvalidDto(invalidDto);
    }

    @Test
    void createMedicalServiceInvalidPrecision() throws Exception {

        NewMedicalServiceDto invalidDto = new NewMedicalServiceDto(
                "Consultation",
                "Description",
                new BigDecimal("1500.123"),
                30,
                1L
        );

        assertInvalidDto(invalidDto);
    }

    @Test
    void createMedicalServiceZeroDuration() throws Exception {

        NewMedicalServiceDto invalidDto = new NewMedicalServiceDto(
                "Consultation",
                "Description",
                new BigDecimal("1500.50"),
                0,
                1L
        );

        assertInvalidDto(invalidDto);
    }

    // SECURITY

    @Test
    @WithAnonymousUser
    void createMedicalServiceUnauthorized() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                newMedicalServiceDto)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(medicalServiceService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void createMedicalServiceForbiddenForUser() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                newMedicalServiceDto)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(medicalServiceService);
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void createMedicalServiceForbiddenForService() throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                newMedicalServiceDto)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(medicalServiceService);
    }

    private void assertInvalidDto(NewMedicalServiceDto dto)
            throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(medicalServiceService);
    }
}