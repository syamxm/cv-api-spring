package com.syamxm.cvapi.ats;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.syamxm.cvapi.config.SecurityConfig;
import com.syamxm.cvapi.cv.dto.AwardDto;
import com.syamxm.cvapi.cv.dto.EducationDto;
import com.syamxm.cvapi.cv.dto.ExperienceDto;
import com.syamxm.cvapi.cv.dto.LanguageDto;
import com.syamxm.cvapi.cv.dto.ProfileDto;
import com.syamxm.cvapi.cv.dto.ResumeProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeResponse;
import com.syamxm.cvapi.cv.dto.SkillDto;
import com.syamxm.cvapi.cv.service.CvService;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AtsController.class)
@Import({AtsService.class, PdfRenderer.class, SecurityConfig.class})
class AtsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CvService cvService;

    @BeforeEach
    void stubResume() {
        given(cvService.getResume()).willReturn(sampleResume());
    }

    @Test
    void htmlIsSingleColumnAndFreeOfTables() throws Exception {
        String html = mockMvc.perform(get("/api/cv/ats").accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "text/html;charset=UTF-8"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(html).doesNotContain("<table").doesNotContain("<td").doesNotContain("column-count");
        assertThat(html).contains("Ahmad Syamim bin Mohd Nizam");
        assertKeywordOrder(html, "Summary", "Projects", "Experience", "Education",
                "Skills", "Languages");
    }

    @Test
    void pdfRoundTripsBackToOrderedSectionHeadings() throws Exception {
        byte[] pdf = mockMvc.perform(get("/api/cv/ats").accept(MediaType.APPLICATION_PDF))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"ahmad-syamim-bin-mohd-nizam-resume.pdf\""))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5)).isEqualTo("%PDF-");

        String extracted;
        try (PDDocument document = Loader.loadPDF(pdf)) {
            assertThat(document.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            extracted = new PDFTextStripper().getText(document);
        }

        assertKeywordOrder(extracted, "SUMMARY", "PROJECTS", "EXPERIENCE", "EDUCATION",
                "SKILLS", "LANGUAGES");
        assertThat(extracted)
                .contains("Ahmad Syamim bin Mohd Nizam")
                .contains("ahmadsyamim200@gmail.com")
                .contains("Docker")
                .contains("TaskFlow (Maintained)")
                .contains("Technologies: Docker, React")
                .contains("GitHub: https://github.com/syamxm/taskflow")
                .contains("Live demo: https://taskflow.syamxm.com")
                .contains("Universiti Teknologi MARA (UiTM)")
                .contains("CGPA 3.66")
                .contains("October 2023 – Expected March 2027")
                .contains("Supervised an exam hall")
                .contains("English (Fluent)");
    }

    @Test
    void plainTextUsesUppercaseHeadingsInOrder() throws Exception {
        String text = mockMvc.perform(get("/api/cv/ats").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(text).doesNotContain("<").doesNotContain("&nbsp;");
        assertKeywordOrder(text, "SUMMARY", "PROJECTS", "EXPERIENCE", "EDUCATION",
                "SKILLS", "LANGUAGES");
        assertThat(text)
                .contains("- Supervised an exam hall of 20+ students")
                .contains("Exam Invigilator\nCommunity Tuition Group, Selangor\nMay 2025");
    }

    @Test
    void unsupportedRepresentationIsRejected() throws Exception {
        mockMvc.perform(get("/api/cv/ats").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void browserAcceptHeaderSelectsHtml() throws Exception {
        mockMvc.perform(get("/api/cv/ats")
                        .header(HttpHeaders.ACCEPT,
                                "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "text/html;charset=UTF-8"));
    }

    @Test
    void wildcardAcceptResolvesToPdfDownload() throws Exception {
        mockMvc.perform(get("/api/cv/ats").accept(MediaType.ALL))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE));
    }

    private static void assertKeywordOrder(String content, String... keywords) {
        String haystack = content;
        int previous = -1;
        for (String keyword : keywords) {
            int index = haystack.indexOf(keyword);
            assertThat(index)
                    .withFailMessage("'%s' missing or out of order in:%n%s", keyword, haystack)
                    .isGreaterThan(previous);
            previous = index;
        }
    }

    private static ResumeResponse sampleResume() {
        ProfileDto profile = new ProfileDto(
                1,
                "Ahmad Syamim bin Mohd Nizam",
                "Computer Science Student - DevOps and Infrastructure",
                "Shah Alam, Selangor, Malaysia",
                "No 28 Jalan Palma",
                "ahmadsyamim200@gmail.com",
                "+60177967290",
                "https://github.com/syamxm",
                "https://www.linkedin.com/in/syamxm",
                "Final-year CS student specialising in DevOps.");

        ExperienceDto experience = new ExperienceDto(
                1, "Community Tuition Group", "Exam Invigilator", "Selangor",
                "May 2025", "May 2025",
                new String[] {"Supervised an exam hall of 20+ students independently"},
                "Supervised an exam hall.", 1, true);

        EducationDto education = new EducationDto(
                1, "Universiti Teknologi MARA (UiTM)", "Bachelor of Computer Science (Honours)",
                null, "Shah Alam, Selangor", "October 2023", "Expected March 2027", "3.66",
                new String[] {"Dean's List every semester"}, 1);

        ResumeProjectDto project = new ResumeProjectDto(
                1, "TaskFlow", "MERN task manager with a security-gated CI/CD pipeline.",
                new String[] {"Docker", "React"}, "Maintained",
                "https://github.com/syamxm/taskflow", "https://taskflow.syamxm.com", false, 1);

        return new ResumeResponse(
                profile,
                List.of(experience),
                List.of(education),
                List.of(new SkillDto(1, "Infrastructure and DevOps", 1, "Docker", 1),
                        new SkillDto(2, "Infrastructure and DevOps", 1, "Linux", 2),
                        new SkillDto(3, "Security", 2, "Trivy", 1)),
                List.of(project),
                List.<AwardDto>of(),
                List.of(new LanguageDto(1, "English", "Fluent")));
    }
}
