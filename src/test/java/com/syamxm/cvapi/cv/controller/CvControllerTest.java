package com.syamxm.cvapi.cv.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.syamxm.cvapi.cv.dto.AwardDto;
import com.syamxm.cvapi.cv.dto.CvResponse;
import com.syamxm.cvapi.cv.dto.EducationDto;
import com.syamxm.cvapi.cv.dto.ExperienceDto;
import com.syamxm.cvapi.cv.dto.LanguageDto;
import com.syamxm.cvapi.cv.dto.ProfileDto;
import com.syamxm.cvapi.cv.dto.ProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeResponse;
import com.syamxm.cvapi.cv.dto.SkillDto;
import com.syamxm.cvapi.cv.dto.TraitDto;
import com.syamxm.cvapi.config.SecurityConfig;
import com.syamxm.cvapi.cv.service.CvService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CvController.class)
@Import(SecurityConfig.class)
class CvControllerTest {

    private static final ProfileDto PROFILE = new ProfileDto(
            1, "Ahmad Syamim bin Mohd Nizam", "CS Student", "Shah Alam", "No 28",
            "ahmadsyamim200@gmail.com", "+60177967290",
            "https://github.com/syamxm", "https://www.linkedin.com/in/syamxm",
            "https://syamxm.com", "Summary");

    private static final ExperienceDto EXPERIENCE = new ExperienceDto(
            1, "Subway", "Crew", "Puncak Alam", "April 2022", "July 2022",
            new String[] {"Handled peak operations"}, "Short bullet", 2, true);

    private static final EducationDto EDUCATION = new EducationDto(
            1, "UiTM", "BCS", null, "Shah Alam", "October 2023", "Expected March 2027",
            "3.66", new String[] {"Dean's List"}, 1);

    private static final SkillDto SKILL = new SkillDto(1, "Security", 2, "Nmap", 1);

    private static final ProjectDto PROJECT = new ProjectDto(
            1, "TaskFlow", "Long description", new String[] {"React"}, "Maintained",
            "https://github.com/syamxm/taskflow", "https://taskflow.syamxm.com",
            false, 2, true, "Short description");

    private static final ResumeProjectDto RESUME_PROJECT = new ResumeProjectDto(
            1, "TaskFlow", "Short description", new String[] {"React"}, "Maintained",
            "https://github.com/syamxm/taskflow", "https://taskflow.syamxm.com", false, 2);

    private static final LanguageDto LANGUAGE = new LanguageDto(1, "English", "Fluent");

    private static final TraitDto TRAIT = new TraitDto(1, "Persistent", 2);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CvService cvService;

    @Test
    void fullCvSerialisesEverySectionWithSnakeCaseKeys() throws Exception {
        given(cvService.getFullCv()).willReturn(new CvResponse(
                PROFILE, List.of(EXPERIENCE), List.of(EDUCATION), List.of(SKILL),
                List.of(PROJECT), List.of(), List.of(LANGUAGE), List.of(TRAIT)));

        mockMvc.perform(get("/api/cv"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.profile.name").value("Ahmad Syamim bin Mohd Nizam"))
                .andExpect(jsonPath("$.experience[0].start_date").value("April 2022"))
                .andExpect(jsonPath("$.experience[0].resume_bullet").value("Short bullet"))
                .andExpect(jsonPath("$.experience[0].in_resume").value(true))
                .andExpect(jsonPath("$.education[0].field").isEmpty())
                .andExpect(jsonPath("$.skills[0].category_order").value(2))
                .andExpect(jsonPath("$.projects[0].tech_stack[0]").value("React"))
                .andExpect(jsonPath("$.projects[0].resume_description").value("Short description"))
                .andExpect(jsonPath("$.awards").isEmpty())
                .andExpect(jsonPath("$.languages[0].level").value("Fluent"))
                .andExpect(jsonPath("$.traits[0].name").value("Persistent"));
    }

    @Test
    void fullCvKeepsNodeSectionOrdering() throws Exception {
        given(cvService.getFullCv()).willReturn(new CvResponse(
                PROFILE, List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of()));

        String json = mockMvc.perform(get("/api/cv"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertKeyOrder(json, "profile", "experience", "education", "skills",
                "projects", "awards", "languages", "traits");
    }

    @Test
    void resumeDropsTraitsAndNarrowsProjects() throws Exception {
        given(cvService.getResume()).willReturn(new ResumeResponse(
                PROFILE, List.of(EXPERIENCE), List.of(EDUCATION), List.of(SKILL),
                List.of(RESUME_PROJECT), List.of(), List.of(LANGUAGE)));

        mockMvc.perform(get("/api/cv/resume"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.traits").doesNotExist())
                .andExpect(jsonPath("$.projects[0].description").value("Short description"))
                .andExpect(jsonPath("$.projects[0].in_resume").doesNotExist())
                .andExpect(jsonPath("$.projects[0].resume_description").doesNotExist())
                .andExpect(jsonPath("$.projects[0].private_repo").value(false));
    }

    @Test
    void profileIsReturnedAsSingleElementArray() throws Exception {
        given(cvService.getProfile()).willReturn(List.of(PROFILE));

        mockMvc.perform(get("/api/cv/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("ahmadsyamim200@gmail.com"));
    }

    @Test
    void sectionEndpointsReturnArrays() throws Exception {
        given(cvService.getExperience()).willReturn(List.of(EXPERIENCE));
        given(cvService.getEducation()).willReturn(List.of(EDUCATION));
        given(cvService.getSkills()).willReturn(List.of(SKILL));
        given(cvService.getProjects()).willReturn(List.of(PROJECT));
        given(cvService.getAwards()).willReturn(List.<AwardDto>of());
        given(cvService.getLanguages()).willReturn(List.of(LANGUAGE));

        mockMvc.perform(get("/api/cv/experience"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bullets[0]").value("Handled peak operations"));
        mockMvc.perform(get("/api/cv/education"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].achievements[0]").value("Dean's List"));
        mockMvc.perform(get("/api/cv/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Nmap"));
        mockMvc.perform(get("/api/cv/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].github_url").value("https://github.com/syamxm/taskflow"));
        mockMvc.perform(get("/api/cv/awards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/cv/languages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("English"));
    }

    @Test
    void databaseFailureReturnsSanitisedError() throws Exception {
        doThrow(new DataAccessResourceFailureException("connection refused to 10.0.0.5:5454"))
                .when(cvService).getFullCv();

        mockMvc.perform(get("/api/cv"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Database error"))
                .andExpect(jsonPath("$.path").value("/api/cv"))
                .andExpect(content().string(not(containsString("10.0.0.5"))));
    }

    private static void assertKeyOrder(String json, String... keys) {
        int previous = -1;
        for (String key : keys) {
            int index = json.indexOf("\"" + key + "\"");
            if (index <= previous) {
                throw new AssertionError("key '" + key + "' is out of order in: " + json);
            }
            previous = index;
        }
    }
}
