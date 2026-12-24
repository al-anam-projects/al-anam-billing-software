
package org.example.backend.bussinessSetings.repo;

import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessSettingsRepository
        extends JpaRepository<BusinessSettings, Long> {

    Optional<BusinessSettings> findFirstByStatusTrue();

    Optional<BusinessSettings> findFirstByOrderByIdAsc();

}
