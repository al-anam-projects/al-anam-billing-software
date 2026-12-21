
package org.example.backend.bussinessSetings.repo;


import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusinessSettingsRepository
        extends JpaRepository<BusinessSettings, Long> {

    // Get all active business settings
    List<BusinessSettings> findByStatusTrue();

    // Get the active business settings
    Optional<BusinessSettings> findFirstByStatusTrue();

    // Check whether an active business exists
    boolean existsByStatusTrue();

    // Find settings by business name
    List<BusinessSettings> findByBusinessNameContainingIgnoreCase(
            String businessName
    );
}
