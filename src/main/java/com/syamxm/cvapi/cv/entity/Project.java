package com.syamxm.cvapi.cv.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "tech_stack")
    private String[] techStack;

    private String status;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "demo_url")
    private String demoUrl;

    @Column(name = "private_repo")
    private Boolean privateRepo;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "in_resume")
    private Boolean inResume;

    @Column(name = "resume_description")
    private String resumeDescription;

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String[] getTechStack() {
        return techStack;
    }

    public String getStatus() {
        return status;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public String getDemoUrl() {
        return demoUrl;
    }

    public Boolean getPrivateRepo() {
        return privateRepo;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public Boolean getInResume() {
        return inResume;
    }

    public String getResumeDescription() {
        return resumeDescription;
    }
}
