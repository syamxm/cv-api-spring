package com.syamxm.cvapi.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
@Import({SecurityConfig.class, PageControllerNoTrackingTest.TrackingDisabled.class})
class PageControllerNoTrackingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AtsPageImageService pageImages;

    @TestConfiguration
    static class TrackingDisabled {
        @Bean
        UmamiProperties umamiProperties() {
            return new UmamiProperties("", "", "", "", "", Duration.ofSeconds(2));
        }
    }

    @Test
    void trackingTagIsOmittedButThePageStillRenders() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("data-website-id"))))
                .andExpect(content().string(not(containsString("script.js"))))
                .andExpect(content().string(containsString("id=\"resume\"")))
                .andExpect(content().string(containsString("/resume.js?v=12")));
    }
}
