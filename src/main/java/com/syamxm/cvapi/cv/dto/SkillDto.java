package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Skill;

public record SkillDto(
        Integer id,
        String category,
        Integer categoryOrder,
        String name,
        Integer sortOrder) {

    public static SkillDto from(Skill skill) {
        return new SkillDto(
                skill.getId(),
                skill.getCategory(),
                skill.getCategoryOrder(),
                skill.getName(),
                skill.getSortOrder());
    }
}
