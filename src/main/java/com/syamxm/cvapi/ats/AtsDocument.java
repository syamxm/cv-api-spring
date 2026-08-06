package com.syamxm.cvapi.ats;

import java.util.List;

/**
 * Flattened, pre-formatted view of the resume. Every join and date range is resolved here so the
 * HTML template and the plain-text renderer emit the same content from the same fields.
 */
public record AtsDocument(
        String name,
        String title,
        String contactLine,
        String linksLine,
        String summary,
        List<Work> projects,
        List<Job> experience,
        List<Study> education,
        List<SkillGroup> skillGroups,
        List<Honor> awards,
        List<String> languages) {

    public record SkillGroup(String category, String names) {
    }

    public record Job(String role, String companyLine, String dateLine, List<String> bullets) {
    }

    public record Study(
            String institution, String degreeLine, String dateLine, List<String> achievements) {
    }

    public record Work(
            String name,
            String status,
            String technologies,
            String description,
            String githubUrl,
            String demoUrl) {
    }

    public record Honor(String title, String description) {
    }
}
