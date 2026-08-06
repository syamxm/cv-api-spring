package com.syamxm.cvapi.cv.dto;

import java.util.List;

public record ResumeResponse(
        ProfileDto profile,
        List<ExperienceDto> experience,
        List<EducationDto> education,
        List<SkillDto> skills,
        List<ResumeProjectDto> projects,
        List<AwardDto> awards,
        List<LanguageDto> languages) {
}
