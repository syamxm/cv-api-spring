package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Trait;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TraitRepository extends JpaRepository<Trait, Integer> {

    List<Trait> findAllByOrderBySortOrderAsc();
}
