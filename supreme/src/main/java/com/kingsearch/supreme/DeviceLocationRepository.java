
package com.kingsearch.supreme;

import com.kingsearch.supreme.model.DeviceLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceLocationRepository
        extends JpaRepository<DeviceLocation, Long> {

    List<DeviceLocation> findByTrackedDevice_IdOrderByRecordedAtDesc(Long deviceId);

    Optional<DeviceLocation> findFirstByTrackedDevice_IdOrderByRecordedAtDesc(Long deviceId);
}
