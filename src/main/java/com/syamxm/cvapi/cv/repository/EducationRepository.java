package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Education;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EducationRepository extends JpaRepository<Education, Integer> {

    List<Education> findAllByOrderBySortOrderAsc();
}
