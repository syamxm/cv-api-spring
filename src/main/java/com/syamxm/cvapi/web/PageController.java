package com.syamxm.cvapi.web;

import com.syamxm.cvapi.ats.AtsPageImageService;
import com.syamxm.cvapi.stats.UmamiProperties;
import java.util.stream.IntStream;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Serves the two page shells. All content is rendered in the browser from the JSON API — these
 * templates exist only so the analytics tag can be configured rather than hardcoded.
 */
@Controller
public class PageController {

    private final UmamiProperties umami;
    private final AtsPageImageService pageImages;

    public PageController(UmamiProperties umami, AtsPageImageService pageImages) {
        this.umami = umami;
        this.pageImages = pageImages;
    }

    /**
     * ATS mode is a distinct URL so it can be linked and shared, and the layout choice lives in
     * the URL for the same reason. The sheets are rasterised from the same PDF the download
     * serves, so the preview cannot drift from the file.
     */
    @GetMapping(path = "/", params = "view=ats", produces = MediaType.TEXT_HTML_VALUE)
    public String atsView(
            @RequestParam(name = "layout", defaultValue = "stacked") String layout, Model model) {
        int pageCount = pageImages.pageCount();

        addTracking(model);
        model.addAttribute("pageCount", pageCount);
        model.addAttribute("layout", "side".equals(layout) ? "side" : "stacked");
        model.addAttribute("pages", IntStream.rangeClosed(1, pageCount).boxed().toList());
        return "ats-view";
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
