package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Education;

public record EducationDto(
        Integer id,
        String institution,
        String degree,
        String field,
        String location,
        String startDate,
        String endDate,
        String gpa,
        String[] achievements,
        Integer sortOrder) {

    public static EducationDto from(Education education) {
        return new EducationDto(
                education.getId(),
                education.getInstitution(),
                education.getDegree(),
                education.getField(),
                education.getLocation(),
                education.getStartDate(),
                education.getEndDate(),
                education.getGpa(),
                education.getAchievements(),
                education.getSortOrder());
    }
}
