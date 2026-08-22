package com.syamxm.cvapi.ats;

import com.syamxm.cvapi.cv.dto.EducationDto;
import com.syamxm.cvapi.cv.dto.ExperienceDto;
import com.syamxm.cvapi.cv.dto.ProfileDto;
import com.syamxm.cvapi.cv.dto.ResumeProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeResponse;
import com.syamxm.cvapi.cv.dto.SkillDto;
import com.syamxm.cvapi.cv.service.CvService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class AtsService {

    private static final String EN_DASH = "–";

    private final CvService cvService;
    private final TemplateEngine templateEngine;

    public AtsService(CvService cvService, TemplateEngine templateEngine) {
        this.cvService = cvService;
        this.templateEngine = templateEngine;
    }

    public String renderHtml() {
        Context context = new Context();
        context.setVariable("doc", buildDocument());
        return templateEngine.process("ats", context);
    }

    public String renderText() {
        return AtsTextRenderer.render(buildDocument());
    }

    public AtsDocument buildDocument() {
        ResumeResponse resume = cvService.getResume();
        ProfileDto profile = resume.profile();

        return new AtsDocument(
                profile.name(),
                profile.title(),
                join(" | ", profile.location(), profile.phone(), profile.email()),
                join(" | ", profile.github(), profile.linkedin(), profile.website()),
                profile.summary(),
                resume.projects().stream().map(AtsService::toWork).toList(),
                resume.experience().stream().map(AtsService::toJob).toList(),
                resume.education().stream().map(AtsService::toStudy).toList(),
                toSkillGroups(resume.skills()),
                resume.awards().stream()
                        .map(award -> new AtsDocument.Honor(award.title(), award.description()))
                        .toList(),
                resume.languages().stream()
                        .map(language -> language.name() + " (" + language.level() + ")")
                        .toList());
    }

    private static AtsDocument.Work toWork(ResumeProjectDto project) {
        return new AtsDocument.Work(
                project.name(),
                project.status(),
                String.join(", ", toList(project.techStack())),
                project.description(),
                project.githubUrl(),
                project.demoUrl());
    }

    private static AtsDocument.Job toJob(ExperienceDto experience) {
        return new AtsDocument.Job(
                experience.role(),
                join(", ", experience.company(), experience.location()),
                dateRange(experience.startDate(), experience.endDate()),
                toList(experience.bullets()));
    }

    private static AtsDocument.Study toStudy(EducationDto education) {
        String gpa = education.gpa() != null ? "CGPA " + education.gpa() : null;
        return new AtsDocument.Study(
                education.institution(),
                join(", ", education.degree(), education.location(), gpa),
                dateRange(education.startDate(), education.endDate()),
                toList(education.achievements()));
    }

    private static List<AtsDocument.SkillGroup> toSkillGroups(List<SkillDto> skills) {
        Map<String, List<String>> grouped = new LinkedHashMap<>();
        for (SkillDto skill : skills) {
            grouped.computeIfAbsent(skill.category(), key -> new ArrayList<>()).add(skill.name());
        }
        return grouped.entrySet().stream()
                .map(entry -> new AtsDocument.SkillGroup(
                        entry.getKey(), String.join(", ", entry.getValue())))
                .toList();
    }

    private static String dateRange(String start, String end) {
        if (end == null || end.equals(start)) {
            return start;
        }
        return start + " " + EN_DASH + " " + end;
    }

    private static String join(String separator, String... parts) {
        return Stream.of(parts)
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(separator));
    }

    private static List<String> toList(String[] values) {
        return values == null ? List.of() : Arrays.asList(values);
    }
}
