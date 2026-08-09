package com.syamxm.cvapi.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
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
@Import({SecurityConfig.class, AtsViewPageTest.NoTracking.class})
class AtsViewPageTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AtsPageImageService pageImages;

    @TestConfiguration
    static class NoTracking {
        @Bean
        UmamiProperties umamiProperties() {
            return new UmamiProperties("", "", "", "", "", Duration.ofSeconds(2));
        }
    }

    @Test
    void showsOneSheetPerRenderedPage() throws Exception {
        given(pageImages.pageCount()).willReturn(2);

        mockMvc.perform(get("/").param("view", "ats"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(containsString("/api/cv/ats/pages/1")))
                .andExpect(content().string(containsString("/api/cv/ats/pages/2")))
                .andExpect(content().string(containsString("Page 1 of 2")))
                .andExpect(content().string(containsString("Page 2 of 2")));
    }

    @Test
    void defaultsToStackedLayout() throws Exception {
        given(pageImages.pageCount()).willReturn(2);

        mockMvc.perform(get("/").param("view", "ats"))
                .andExpect(content().string(containsString("class=\"sheets stacked\"")));
    }

    @Test
    void sideLayoutIsSelectableFromTheUrl() throws Exception {
        given(pageImages.pageCount()).willReturn(2);

        mockMvc.perform(get("/").param("view", "ats").param("layout", "side"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("class=\"sheets side\"")));
    }

    @Test
    void unknownLayoutFallsBackToStacked() throws Exception {
        given(pageImages.pageCount()).willReturn(2);

        mockMvc.perform(get("/").param("view", "ats").param("layout", "diagonal"))
                .andExpect(content().string(containsString("class=\"sheets stacked\"")));
    }

    @Test
    void layoutSwitchIsHiddenForASinglePage() throws Exception {
        given(pageImages.pageCount()).willReturn(1);

        mockMvc.perform(get("/").param("view", "ats"))
                .andExpect(content().string(containsString("/api/cv/ats/pages/1")))
                .andExpect(content().string(not(containsString("layout-switch"))));
    }

    @Test
    void carriesDownloadLinks() throws Exception {
        given(pageImages.pageCount()).willReturn(1);

        mockMvc.perform(get("/").param("view", "ats"))
                .andExpect(content().string(containsString("/api/cv/ats?format=pdf")))
                .andExpect(content().string(containsString("/api/cv/ats?format=txt")))
                .andExpect(content().string(containsString("href=\"/\"")));
    }

    @Test
    void plainRootIsUnaffectedByTheToggle() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"resume\"")))
                .andExpect(content().string(containsString("href=\"/?view=ats\"")));
    }

    @Test
    void carriesTheLiveCounterPlaceholder() throws Exception {
        given(pageImages.pageCount()).willReturn(1);

        mockMvc.perform(get("/").param("view", "ats"))
                .andExpect(content().string(containsString("data-live-counter")))
                .andExpect(content().string(containsString("/live-counter.js")));
    }
}
