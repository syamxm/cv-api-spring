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
@Table(name = "experience")
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false)
    private String role;

    private String location;

    @Column(name = "start_date", nullable = false)
    private String startDate;

    @Column(name = "end_date")
    private String endDate;

    @JdbcTypeCode(SqlTypes.ARRAY)
    private String[] bullets;

    @Column(name = "resume_bullet")
    private String resumeBullet;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "in_resume")
    private Boolean inResume;

    public Integer getId() {
        return id;
    }

    public String getCompany() {
        return company;
    }

    public String getRole() {
        return role;
    }

    public String getLocation() {
        return location;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String[] getBullets() {
        return bullets;
    }

    public String getResumeBullet() {
        return resumeBullet;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public Boolean getInResume() {
        return inResume;
    }
}
