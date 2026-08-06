package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Project;

public record ProjectDto(
        Integer id,
        String name,
        String description,
        String[] techStack,
        String status,
        String githubUrl,
        String demoUrl,
        Boolean privateRepo,
        Integer sortOrder,
        Boolean inResume,
        String resumeDescription) {

    public static ProjectDto from(Project project) {
        return new ProjectDto(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getTechStack(),
                project.getStatus(),
                project.getGithubUrl(),
                project.getDemoUrl(),
                project.getPrivateRepo(),
                project.getSortOrder(),
                project.getInResume(),
                project.getResumeDescription());
    }
}
