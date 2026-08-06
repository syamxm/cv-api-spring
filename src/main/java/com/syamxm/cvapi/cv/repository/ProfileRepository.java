package com.syamxm.cvapi.cv.repository;

import com.syamxm.cvapi.cv.entity.Profile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Integer> {

    Optional<Profile> findFirstByOrderByIdAsc();
}
