package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Award;

public record AwardDto(
        Integer id,
        String title,
        String description,
        Integer sortOrder) {

    public static AwardDto from(Award award) {
        return new AwardDto(
                award.getId(),
                award.getTitle(),
                award.getDescription(),
                award.getSortOrder());
    }
}
