package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Experience;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperienceRepository extends JpaRepository<Experience, Integer> {

    List<Experience> findAllByOrderBySortOrderAsc();

    List<Experience> findAllByInResumeTrueOrderBySortOrderAsc();
}
