package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Award;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AwardRepository extends JpaRepository<Award, Integer> {

    List<Award> findAllByOrderBySortOrderAsc();
}
