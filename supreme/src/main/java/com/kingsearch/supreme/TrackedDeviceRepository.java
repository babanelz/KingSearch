
package com.kingsearch.supreme;

import com.kingsearch.supreme.model.TrackedDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrackedDeviceRepository
        extends JpaRepository<TrackedDevice, Long> {

    Optional<TrackedDevice> findByDeviceUuid(String deviceUuid);
    Optional<TrackedDevice> findByItem_Id(Long itemId);
}

