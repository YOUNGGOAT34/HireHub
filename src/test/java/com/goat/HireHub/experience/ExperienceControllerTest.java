package com.goat.HireHub.experience;

import com.goat.HireHub.ControllerBase;
import com.goat.HireHub.exception.ResourceNotFoundException;
import com.goat.HireHub.experience.dto.ExperienceRequest;
import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExperienceController.class)
class ExperienceControllerTest extends ControllerBase {

    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    ExperienceService experienceService;

    private static final String VALID_BODY = """
            {"jobTitle":"Backend Developer","companyName":"Safaricom",
             "startDate":"2021-01-01","endDate":"2023-06-01","isCurrent":false,
             "description":"Built REST APIs"}
            """;

    //happy paths

    @Test
    void addExperience_validBody_returns201AndPassesValuesToService() throws Exception {
        when(experienceService.addExperience(any(ExperienceRequest.class)))
                .thenReturn(sampleExperience(10L, "Backend Developer"));

        mockMvc.perform(post("/users/me/experiences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.jobTitle").value("Backend Developer"));

        ArgumentCaptor<ExperienceRequest> captor = ArgumentCaptor.forClass(ExperienceRequest.class);
        verify(experienceService).addExperience(captor.capture());
        assertEquals("Backend Developer", captor.getValue().jobTitle());
        assertEquals("Safaricom", captor.getValue().companyName());
        assertEquals(LocalDate.of(2021, 1, 1), captor.getValue().startDate());
    }

    @Test
    void addExperience_currentJobWithoutEndDate_returns201() throws Exception {
        when(experienceService.addExperience(any(ExperienceRequest.class)))
                .thenReturn(sampleExperience(11L, "Backend Developer"));

        mockMvc.perform(post("/users/me/experiences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jobTitle":"Backend Developer","companyName":"Safaricom",
                                  "description":"implemented low latency backend services",
                                 "startDate":"2023-07-01","isCurrent":true}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void updateExperience_validBody_returns200() throws Exception {
        when(experienceService.updateExperience(eq(5L), any()))
                .thenReturn(sampleExperience(5L, "Senior Backend Developer"));

        mockMvc.perform(put("/users/me/experiences/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle").value("Senior Backend Developer"));
    }

    @Test
    void deleteExperience_whenAllowed_returns204WithEmptyBody() throws Exception {
        mockMvc.perform(delete("/users/me/experiences/5"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(experienceService).deleteExperienceById(5L);
    }

    @Test
    void getUserExperiences_returnsListAsJsonArray() throws Exception {
        when(experienceService.getAllExperiencesByUserId(1L)).thenReturn(List.of(
                sampleExperience(1L, "Senior Developer"),
                sampleExperience(2L, "Junior Developer")));

        mockMvc.perform(get("/users/1/experiences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].jobTitle").value("Senior Developer"));
    }

    @Test
    void getUserExperiences_whenNone_returns200WithEmptyArray() throws Exception {
        when(experienceService.getAllExperiencesByUserId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/users/1/experiences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }


    //validation on writes

    @ParameterizedTest
    @ValueSource(strings = {
            // blank job title
            """
            {"jobTitle":"","companyName":"Safaricom","startDate":"2021-01-01","isCurrent":false}
            """,
            // missing job title
            """
            {"companyName":"Safaricom","startDate":"2021-01-01","isCurrent":false}
            """,
            // missing start date
            """
            {"jobTitle":"Backend Developer","companyName":"Safaricom","isCurrent":false}
            """,
            // wrong date format
            """
            {"jobTitle":"Backend Developer","companyName":"Safaricom","startDate":"01/01/2021","isCurrent":false}
            """,
            // malformed JSON
            """
            {"jobTitle":
            """,
            "{}"
    })
    void addExperience_invalidBody_returns400(String body) throws Exception {
        mockMvc.perform(post("/users/me/experiences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(experienceService);
    }

    @Test
    void addExperience_jobTitleTooLong_returns400() throws Exception {
        String body = """
                {"jobTitle":"%s","companyName":"Safaricom","startDate":"2021-01-01","isCurrent":false}
                """.formatted("a".repeat(256));   // adjust to your @Size max

        mockMvc.perform(post("/users/me/experiences").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(experienceService);
    }

    @Test
    void addExperience_emptyBody_returns400() throws Exception {
        mockMvc.perform(post("/users/me/experiences").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(experienceService);
    }

    // These three need rules your DTO may not have yet (@AssertTrue methods on the record).
    @Test
    void addExperience_endDateBeforeStartDate_returns400() throws Exception {
        String body = """
                {"jobTitle":"Backend Developer","companyName":"Safaricom",
                 "startDate":"2023-01-01","endDate":"2022-01-01","isCurrent":false}
                """;

        mockMvc.perform(post("/users/me/experiences").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addExperience_currentButHasEndDate_returns400() throws Exception {
        String body = """
                {"jobTitle":"Backend Developer","companyName":"Safaricom",
                 "startDate":"2021-01-01","endDate":"2023-01-01","isCurrent":true}
                """;

        mockMvc.perform(post("/users/me/experiences").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addExperience_neitherCompanyNorCompanyName_returns400() throws Exception {
        String body = """
                {"jobTitle":"Backend Developer","startDate":"2021-01-01","isCurrent":false}
                """;

        mockMvc.perform(post("/users/me/experiences").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
            {"jobTitle":"","companyName":"Safaricom","startDate":"2021-01-01","isCurrent":false}
            """,
            """
            {"companyName":"Safaricom","startDate":"2021-01-01","isCurrent":false}
            """,
            """
            {"jobTitle":"Backend Developer","companyName":"Safaricom","isCurrent":false}
            """
    })
    void updateExperience_invalidBody_returns400(String body) throws Exception {
        mockMvc.perform(put("/users/me/experiences/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(experienceService);
    }


    //missing resources

    @Test
    void updateExperience_whenRecordMissing_returns404() throws Exception {
        when(experienceService.updateExperience(eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("Experience", 99L));

        mockMvc.perform(put("/users/me/experiences/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Experience not found with id 99"));
    }

    @Test
    void deleteExperience_whenRecordMissing_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Experience", 99L))
                .when(experienceService).deleteExperienceById(99L);

        mockMvc.perform(delete("/users/me/experiences/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUserExperiences_whenUserMissing_returns404() throws Exception {
        when(experienceService.getAllExperiencesByUserId(99L))
                .thenThrow(new ResourceNotFoundException("User", 99L));

        mockMvc.perform(get("/users/99/experiences"))
                .andExpect(status().isNotFound());
    }

    //permissions-->when service returns 403
    @Test
    void updateExperience_whenNotOwner_returns403() throws Exception {
        when(experienceService.updateExperience(eq(5L), any()))
                .thenThrow(new AccessDeniedException("You do not have permission to update this experience record."));

        mockMvc.perform(put("/users/me/experiences/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Access denied"));
    }

    @Test
    void deleteExperience_whenNotOwner_returns403() throws Exception {
        doThrow(new AccessDeniedException("You do not have permission to delete this experience record."))
                .when(experienceService).deleteExperienceById(5L);

        mockMvc.perform(delete("/users/me/experiences/5"))
                .andExpect(status().isForbidden());
    }

    //wrong ids and methods

    @ParameterizedTest
    @ValueSource(strings = {"/users/me/experiences/0", "/users/me/experiences/-1", "/users/me/experiences/abc"})
    void deleteExperience_withBadId_returns400(String url) throws Exception {
        mockMvc.perform(delete(url))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(experienceService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/users/me/experiences/0", "/users/me/experiences/abc"})
    void updateExperience_withBadId_returns400(String url) throws Exception {
        mockMvc.perform(put(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(experienceService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/users/0/experiences", "/users/-1/experiences", "/users/abc/experiences", "/users/me/experiences"})
    void getUserExperiences_withBadId_returns400(String url) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(experienceService);
    }

    @Test
    void putAndDeleteWithoutId_return405() throws Exception {
        mockMvc.perform(put("/users/me/experiences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(delete("/users/me/experiences"))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(experienceService);
    }




    private ExperienceSummaryResponse sampleExperience(Long id, String jobTitle) {
        Experience e = new Experience();
        e.setId(id);
        e.setJobTitle(jobTitle);
        e.setCompanyNameRaw("Safaricom");
        e.setStartDate(LocalDate.of(2021, 1, 1));
        e.setEndDate(LocalDate.of(2023, 6, 1));
        return ExperienceSummaryResponse.from(e);
    }


}
