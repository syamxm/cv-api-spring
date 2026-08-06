package com.syamxm.cvapi.cv.service;

import com.syamxm.cvapi.cv.dto.AwardDto;
import com.syamxm.cvapi.cv.dto.CvResponse;
import com.syamxm.cvapi.cv.dto.EducationDto;
import com.syamxm.cvapi.cv.dto.ExperienceDto;
import com.syamxm.cvapi.cv.dto.LanguageDto;
import com.syamxm.cvapi.cv.dto.ProfileDto;
import com.syamxm.cvapi.cv.dto.ProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeResponse;
import com.syamxm.cvapi.cv.dto.SkillDto;
import com.syamxm.cvapi.cv.dto.TraitDto;
import com.syamxm.cvapi.cv.repository.AwardRepository;
import com.syamxm.cvapi.cv.repository.EducationRepository;
import com.syamxm.cvapi.cv.repository.ExperienceRepository;
import com.syamxm.cvapi.cv.repository.LanguageRepository;
import com.syamxm.cvapi.cv.repository.ProfileRepository;
import com.syamxm.cvapi.cv.repository.ProjectRepository;
import com.syamxm.cvapi.cv.repository.SkillRepository;
import com.syamxm.cvapi.cv.repository.TraitRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CvService {

    private final ProfileRepository profiles;
    private final ExperienceRepository experiences;
    private final EducationRepository educations;
    private final SkillRepository skills;
    private final ProjectRepository projects;
    private final AwardRepository awards;
    private final LanguageRepository languages;
    private final TraitRepository traits;

    public CvService(
            ProfileRepository profiles,
            ExperienceRepository experiences,
            EducationRepository educations,
            SkillRepository skills,
            ProjectRepository projects,
            AwardRepository awards,
            LanguageRepository languages,
            TraitRepository traits) {
        this.profiles = profiles;
        this.experiences = experiences;
        this.educations = educations;
        this.skills = skills;
        this.projects = projects;
        this.awards = awards;
        this.languages = languages;
        this.traits = traits;
    }

    public CvResponse getFullCv() {
        return new CvResponse(
                getProfile().stream().findFirst().orElse(null),
                getExperience(),
                getEducation(),
                getSkills(),
                getProjects(),
                getAwards(),
                getLanguages(),
                getTraits());
    }

    public ResumeResponse getResume() {
        List<ResumeProjectDto> resumeProjects =
                projects.findAllByInResumeTrueOrderBySortOrderAsc().stream()
                        .map(ResumeProjectDto::from)
                        .toList();

        List<ExperienceDto> resumeExperience =
                experiences.findAllByInResumeTrueOrderBySortOrderAsc().stream()
                        .map(ExperienceDto::from)
                        .toList();

        return new ResumeResponse(
                getProfile().stream().findFirst().orElse(null),
                resumeExperience,
                getEducation(),
                getSkills(),
                resumeProjects,
                getAwards(),
                getLanguages());
    }

    public List<ProfileDto> getProfile() {
        return profiles.findFirstByOrderByIdAsc().map(ProfileDto::from).stream().toList();
    }

    public List<ExperienceDto> getExperience() {
        return experiences.findAllByOrderBySortOrderAsc().stream().map(ExperienceDto::from).toList();
    }

    public List<EducationDto> getEducation() {
        return educations.findAllByOrderBySortOrderAsc().stream().map(EducationDto::from).toList();
    }

    public List<SkillDto> getSkills() {
        return skills.findAllByOrderByCategoryOrderAscSortOrderAsc().stream()
                .map(SkillDto::from)
                .toList();
    }

    public List<ProjectDto> getProjects() {
        return projects.findAllByOrderBySortOrderAsc().stream().map(ProjectDto::from).toList();
    }

    public List<AwardDto> getAwards() {
        return awards.findAllByOrderBySortOrderAsc().stream().map(AwardDto::from).toList();
    }

    public List<LanguageDto> getLanguages() {
        return languages.findAllByOrderByIdAsc().stream().map(LanguageDto::from).toList();
    }

    public List<TraitDto> getTraits() {
        return traits.findAllByOrderBySortOrderAsc().stream().map(TraitDto::from).toList();
    }
}
