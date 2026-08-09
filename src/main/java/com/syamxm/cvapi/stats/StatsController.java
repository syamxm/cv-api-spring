package com.syamxm.cvapi.stats;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/stats", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Stats", description = "Live site statistics")
public class StatsController {

    private final LiveStatsService liveStatsService;

    public StatsController(LiveStatsService liveStatsService) {
        this.liveStatsService = liveStatsService;
    }

    @GetMapping("/live")
    @Operation(summary = "Visitors active in the last 5 minutes; available=false when Umami is down")
    public LiveStats getLiveVisitors() {
        return liveStatsService.getLiveVisitors();
    }
}
