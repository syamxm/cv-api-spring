package com.syamxm.cvapi.cv.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.syamxm.cvapi.TestcontainersConfiguration;
import com.syamxm.cvapi.cv.entity.Education;
import com.syamxm.cvapi.cv.entity.Experience;
import com.syamxm.cvapi.cv.entity.Language;
import com.syamxm.cvapi.cv.entity.Profile;
import com.syamxm.cvapi.cv.entity.Project;
import com.syamxm.cvapi.cv.entity.Skill;
import com.syamxm.cvapi.cv.entity.Trait;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class CvRepositoryTest {

    @Autowired
    private ProfileRepository profiles;

    @Autowired
    private ExperienceRepository experiences;

    @Autowired
    private EducationRepository educations;

    @Autowired
    private SkillRepository skills;

    @Autowired
    private ProjectRepository projects;

    @Autowired
    private AwardRepository awards;

    @Autowired
    private LanguageRepository languages;

    @Autowired
    private TraitRepository traits;

    @Test
    void seededProfileIsReadable() {
        Optional<Profile> profile = profiles.findFirstByOrderByIdAsc();

        assertThat(profile).isPresent();
        assertThat(profile.get().getName()).isEqualTo("Ahmad Syamim bin Mohd Nizam");
        assertThat(profile.get().getEmail()).isEqualTo("ahmadsyamim200@gmail.com");
    }

    @Test
    void experienceIsOrderedBySortOrderAndMapsTextArrays() {
        List<Experience> all = experiences.findAllByOrderBySortOrderAsc();

        assertThat(all).extracting(Experience::getCompany)
                .containsExactly("Community Tuition Group", "Subway");
        assertThat(all.get(1).getBullets()).hasSize(2);
        assertThat(all.get(1).getBullets()[0])
                .startsWith("Handled high-volume peak operations");
    }

    @Test
    void resumeSubsetFiltersOnInResume() {
        List<Project> resumeProjects = projects.findAllByInResumeTrueOrderBySortOrderAsc();

        assertThat(resumeProjects).isNotEmpty();
        assertThat(resumeProjects).allMatch(Project::getInResume);
        assertThat(resumeProjects).extracting(Project::getSortOrder).isSorted();
        assertThat(resumeProjects).extracting(Project::getName)
                .doesNotContain("Enigma-Java");
    }

    @Test
    void educationCarriesAchievementsArray() {
        List<Education> all = educations.findAllByOrderBySortOrderAsc();

        assertThat(all).hasSize(3);
        assertThat(all.get(0).getAchievements())
                .contains("Dean's List every semester");
        assertThat(all.get(2).getGpa()).isNull();
    }

    @Test
    void skillsAreOrderedByCategoryThenSortOrder() {
        List<Skill> all = skills.findAllByOrderByCategoryOrderAscSortOrderAsc();

        assertThat(all).extracting(Skill::getCategoryOrder).isSorted();
        assertThat(all.get(0).getName()).isEqualTo("Docker");
    }

    @Test
    void projectsCarryTechStackArray() {
        List<Project> all = projects.findAllByOrderBySortOrderAsc();

        assertThat(all).hasSize(7);
        assertThat(all.get(0).getTechStack()).contains("Docker", "Nginx");
    }

    @Test
    void awardsAreEmptyAsSeeded() {
        assertThat(awards.findAllByOrderBySortOrderAsc()).isEmpty();
    }

    @Test
    void languagesAndTraitsAreSeeded() {
        assertThat(languages.findAllByOrderByIdAsc())
                .extracting(Language::getName)
                .containsExactly("English", "Malay");
        assertThat(traits.findAllByOrderBySortOrderAsc())
                .extracting(Trait::getName)
                .startsWith("Willing to learn");
    }
}
