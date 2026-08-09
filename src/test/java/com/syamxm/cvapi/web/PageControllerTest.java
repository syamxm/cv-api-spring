package com.syamxm.cvapi.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.syamxm.cvapi.ats.AtsPageImageService;
import com.syamxm.cvapi.config.SecurityConfig;
import com.syamxm.cvapi.stats.UmamiProperties;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PageController.class)
@Import({SecurityConfig.class, PageControllerTest.TrackingEnabled.class})
class PageControllerTest {

    private static final String WEBSITE_ID = "e19cf580-0823-4d3f-ac6a-2ceda85871f6";
    private static final String SCRIPT_URL = "https://analytics.syamxm.com/script.js";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AtsPageImageService pageImages;

    @TestConfiguration
    static class TrackingEnabled {
        @Bean
        UmamiProperties umamiProperties() {
            return new UmamiProperties("http://umami:3000", "admin", "secret",
                    WEBSITE_ID, SCRIPT_URL, Duration.ofSeconds(2));
        }
    }

    @Test
    void resumePageMatchesTheNodeShell() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("<title>Ahmad Syamim · Resume</title>")))
                .andExpect(content().string(containsString("/resume.css?v=5")))
                .andExpect(content().string(containsString("/shared.js?v=4")))
                .andExpect(content().string(containsString("/resume.js?v=12")))
                .andExpect(content().string(containsString("id=\"resume\"")))
                .andExpect(content().string(containsString("Loading résumé…")))
                .andExpect(content().string(containsString("href=\"/cv\"")));
    }

    @Test
    void cvPageMatchesTheNodeShell() throws Exception {
        mockMvc.perform(get("/cv"))
                .andExpect(status().isOk())
                .andExpect(view().name("cv"))
                .andExpect(content().string(containsString("<title>Ahmad Syamim · CV</title>")))
                .andExpect(content().string(containsString("/cv.css?v=8")))
                .andExpect(content().string(containsString("/shared.js?v=3")))
                .andExpect(content().string(containsString("/cv.js?v=4")))
                .andExpect(content().string(containsString("id=\"cv\"")))
                .andExpect(content().string(containsString("Loading CV…")));
    }

    @Test
    void trackingTagCarriesTheConfiguredWebsiteId() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString(SCRIPT_URL)))
                .andExpect(content().string(containsString(
                        "data-website-id=\"" + WEBSITE_ID + "\"")));
    }

    @Test
    void unknownPathsAreNotFound() throws Exception {
        mockMvc.perform(get("/does-not-exist")).andExpect(status().isNotFound());
    }

    @Test
    void carriesTheLiveCounterPlaceholder() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("data-live-counter")))
                .andExpect(content().string(containsString("/live-counter.js")));
    }
}
