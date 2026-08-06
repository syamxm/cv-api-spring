package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Language;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LanguageRepository extends JpaRepository<Language, Integer> {

    List<Language> findAllByOrderByIdAsc();
}
