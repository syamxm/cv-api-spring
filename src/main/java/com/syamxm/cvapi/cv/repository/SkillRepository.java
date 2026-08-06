package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Skill;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Integer> {

    List<Skill> findAllByOrderByCategoryOrderAscSortOrderAsc();
}
