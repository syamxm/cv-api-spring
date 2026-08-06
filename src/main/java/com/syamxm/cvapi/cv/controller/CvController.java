package com.syamxm.cvapi.cv.controller;

import com.syamxm.cvapi.cv.dto.AwardDto;
import com.syamxm.cvapi.cv.dto.CvResponse;
import com.syamxm.cvapi.cv.dto.EducationDto;
import com.syamxm.cvapi.cv.dto.ExperienceDto;
import com.syamxm.cvapi.cv.dto.LanguageDto;
import com.syamxm.cvapi.cv.dto.ProfileDto;
import com.syamxm.cvapi.cv.dto.ProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeResponse;
import com.syamxm.cvapi.cv.dto.SkillDto;
import com.syamxm.cvapi.cv.service.CvService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/cv", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "CV", description = "Read-only CV content")
public class CvController {

    private final CvService cvService;

    public CvController(CvService cvService) {
        this.cvService = cvService;
    }

    @GetMapping
    @Operation(summary = "Full CV, every section")
    public CvResponse getFullCv() {
        return cvService.getFullCv();
    }

    @GetMapping("/resume")
    @Operation(summary = "Curated one-page resume subset")
    public ResumeResponse getResume() {
        return cvService.getResume();
    }

    @GetMapping("/profile")
    @Operation(summary = "Profile, as a single-element array")
    public List<ProfileDto> getProfile() {
        return cvService.getProfile();
    }

    @GetMapping("/experience")
    @Operation(summary = "Work experience")
    public List<ExperienceDto> getExperience() {
        return cvService.getExperience();
    }

    @GetMapping("/education")
    @Operation(summary = "Education history")
    public List<EducationDto> getEducation() {
        return cvService.getEducation();
    }

    @GetMapping("/skills")
    @Operation(summary = "Skills, grouped by category order")
    public List<SkillDto> getSkills() {
        return cvService.getSkills();
    }

    @GetMapping("/projects")
    @Operation(summary = "Projects")
    public List<ProjectDto> getProjects() {
        return cvService.getProjects();
    }

    @GetMapping("/awards")
    @Operation(summary = "Awards")
    public List<AwardDto> getAwards() {
        return cvService.getAwards();
    }

    @GetMapping("/languages")
    @Operation(summary = "Spoken languages")
    public List<LanguageDto> getLanguages() {
        return cvService.getLanguages();
    }
}
