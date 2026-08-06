package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Project;

/**
 * Resume projects drop {@code in_resume} and {@code resume_description}, and collapse the
 * description to the short resume variant when one exists — mirroring the narrower column
 * list the Node API selects for /api/cv/resume.
 */
public record ResumeProjectDto(
        Integer id,
        String name,
        String description,
        String[] techStack,
        String status,
        String githubUrl,
        String demoUrl,
        Boolean privateRepo,
        Integer sortOrder) {

    public static ResumeProjectDto from(Project project) {
        String description = project.getResumeDescription() != null
                ? project.getResumeDescription()
                : project.getDescription();

        return new ResumeProjectDto(
                project.getId(),
                project.getName(),
                description,
                project.getTechStack(),
                project.getStatus(),
                project.getGithubUrl(),
                project.getDemoUrl(),
                project.getPrivateRepo(),
                project.getSortOrder());
    }
}
