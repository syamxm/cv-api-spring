package com.syamxm.cvapi.ats;

import com.syamxm.cvapi.cv.dto.AwardDto;
import com.syamxm.cvapi.cv.dto.EducationDto;
import com.syamxm.cvapi.cv.dto.ExperienceDto;
import com.syamxm.cvapi.cv.dto.LanguageDto;
import com.syamxm.cvapi.cv.dto.ProfileDto;
import com.syamxm.cvapi.cv.dto.ResumeProjectDto;
import com.syamxm.cvapi.cv.dto.ResumeResponse;
import com.syamxm.cvapi.cv.dto.SkillDto;
import java.util.List;

public final class ResumeFixture {

    private ResumeFixture() {
    }

    public static ResumeResponse sampleResume() {
        ProfileDto profile = new ProfileDto(
                1,
                "Ahmad Syamim bin Mohd Nizam",
                "Computer Science Student - DevOps and Infrastructure",
                "Shah Alam, Selangor, Malaysia",
                "No 28 Jalan Palma",
                "ahmadsyamim200@gmail.com",
                "+60177967290",
                "https://github.com/syamxm",
                "https://www.linkedin.com/in/syamxm",
                "https://syamxm.com",
                "Final-year CS student specialising in DevOps.");

        ExperienceDto experience = new ExperienceDto(
                1, "Community Tuition Group", "Exam Invigilator", "Selangor",
                "May 2025", "May 2025",
                new String[] {"Supervised an exam hall of 20+ students independently"},
                "Supervised an exam hall.", 1, true);

        EducationDto education = new EducationDto(
                1, "Universiti Teknologi MARA (UiTM)", "Bachelor of Computer Science (Honours)",
                null, "Shah Alam, Selangor", "October 2023", "Expected March 2027", "3.66",
                new String[] {"Dean's List every semester"}, 1);

        ResumeProjectDto project = new ResumeProjectDto(
                1, "TaskFlow", "MERN task manager with a security-gated CI/CD pipeline.",
                new String[] {"Docker", "React"}, "Maintained",
                "https://github.com/syamxm/taskflow", "https://taskflow.syamxm.com", false, 1);

        return new ResumeResponse(
                profile,
                List.of(experience),
                List.of(education),
                List.of(new SkillDto(1, "Infrastructure and DevOps", 1, "Docker", 1),
                        new SkillDto(2, "Infrastructure and DevOps", 1, "Linux", 2),
                        new SkillDto(3, "Security", 2, "Trivy", 1)),
                List.of(project),
                List.<AwardDto>of(),
                List.of(new LanguageDto(1, "English", "Fluent")));
    }
}
