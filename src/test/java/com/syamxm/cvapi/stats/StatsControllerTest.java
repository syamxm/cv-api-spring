package com.syamxm.cvapi.stats;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.syamxm.cvapi.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StatsController.class)
@Import(SecurityConfig.class)
class StatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LiveStatsService liveStatsService;

    @Test
    void exposesLiveVisitorCount() throws Exception {
        given(liveStatsService.getLiveVisitors()).willReturn(new LiveStats(4, true));

        mockMvc.perform(get("/api/v1/stats/live"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitors").value(4))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void stillReturnsOkWhenUmamiIsUnavailable() throws Exception {
        given(liveStatsService.getLiveVisitors()).willReturn(new LiveStats(0, false));

        mockMvc.perform(get("/api/v1/stats/live"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitors").value(0))
                .andExpect(jsonPath("$.available").value(false));
    }
}
