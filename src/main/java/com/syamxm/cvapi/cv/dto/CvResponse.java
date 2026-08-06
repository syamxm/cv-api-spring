package com.syamxm.cvapi.cv.dto;

import java.util.List;

public record CvResponse(
        ProfileDto profile,
        List<ExperienceDto> experience,
        List<EducationDto> education,
        List<SkillDto> skills,
        List<ProjectDto> projects,
        List<AwardDto> awards,
        List<LanguageDto> languages,
        List<TraitDto> traits) {
}
