package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Experience;

public record ExperienceDto(
        Integer id,
        String company,
        String role,
        String location,
        String startDate,
        String endDate,
        String[] bullets,
        String resumeBullet,
        Integer sortOrder,
        Boolean inResume) {

    public static ExperienceDto from(Experience experience) {
        return new ExperienceDto(
                experience.getId(),
                experience.getCompany(),
                experience.getRole(),
                experience.getLocation(),
                experience.getStartDate(),
                experience.getEndDate(),
                experience.getBullets(),
                experience.getResumeBullet(),
                experience.getSortOrder(),
                experience.getInResume());
    }
}
