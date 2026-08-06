package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Trait;

public record TraitDto(
        Integer id,
        String name,
        Integer sortOrder) {

    public static TraitDto from(Trait trait) {
        return new TraitDto(
                trait.getId(),
                trait.getName(),
                trait.getSortOrder());
    }
}
