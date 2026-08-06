package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Project;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Integer> {

    List<Project> findAllByOrderBySortOrderAsc();

    List<Project> findAllByInResumeTrueOrderBySortOrderAsc();
}
