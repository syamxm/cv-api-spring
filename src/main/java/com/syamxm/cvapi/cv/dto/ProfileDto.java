package com.syamxm.cvapi.cv.dto;

import com.syamxm.cvapi.cv.entity.Profile;

public record ProfileDto(
        Integer id,
        String name,
        String title,
        String location,
        String address,
        String email,
        String phone,
        String github,
        String linkedin,
        String website,
        String summary) {

    public static ProfileDto from(Profile profile) {
        return new ProfileDto(
                profile.getId(),
                profile.getName(),
                profile.getTitle(),
                profile.getLocation(),
                profile.getAddress(),
                profile.getEmail(),
                profile.getPhone(),
                profile.getGithub(),
                profile.getLinkedin(),
                profile.getWebsite(),
                profile.getSummary());
    }
}
