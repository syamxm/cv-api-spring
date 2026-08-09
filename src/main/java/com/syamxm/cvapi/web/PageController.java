package com.syamxm.cvapi.web;

import com.syamxm.cvapi.stats.UmamiProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the two page shells. All content is rendered in the browser from the JSON API — these
 * templates exist only so the analytics tag can be configured rather than hardcoded.
 */
@Controller
public class PageController {

    private final UmamiProperties umami;

    public PageController(UmamiProperties umami) {
        this.umami = umami;
    }

    @GetMapping("/")
    public String resume(Model model) {
        addTracking(model);
        return "index";
    }

    @GetMapping("/cv")
    public String cv(Model model) {
        addTracking(model);
        return "cv";
    }

    private void addTracking(Model model) {
        if (umami.isTrackingEnabled()) {
            model.addAttribute("umamiScriptUrl", umami.scriptUrl());
            model.addAttribute("umamiWebsiteId", umami.websiteId());
        }
    }
}
