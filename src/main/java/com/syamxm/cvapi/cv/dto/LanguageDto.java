package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Language;

public record LanguageDto(
        Integer id,
        String name,
        String level) {

    public static LanguageDto from(Language language) {
        return new LanguageDto(
                language.getId(),
                language.getName(),
                language.getLevel());
    }
}
