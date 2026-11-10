
package com.kingsearch.supreme.service;

import com.kingsearch.supreme.DeviceLocationRepository;
import com.kingsearch.supreme.ItemRepository;
import com.kingsearch.supreme.model.Item;
import com.kingsearch.supreme.model.User;
import com.kingsearch.supreme.TrackedDeviceRepository;
import com.kingsearch.supreme.model.DeviceLocation;
import com.kingsearch.supreme.model.TrackedDevice;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import java.util.Map;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class DeviceTrackingService {

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();
    private final TrackedDeviceRepository trackedDeviceRepository;
    private final DeviceLocationRepository deviceLocationRepository;
    private final ItemRepository itemRepository;

    public DeviceTrackingService(
            TrackedDeviceRepository trackedDeviceRepository,
            DeviceLocationRepository deviceLocationRepository,
            ItemRepository itemRepository) {

        this.trackedDeviceRepository = trackedDeviceRepository;
        this.deviceLocationRepository = deviceLocationRepository;
        this.itemRepository = itemRepository;
    }
    @Transactional
    public String generateDeviceUuid() {
        return UUID.randomUUID().toString();
    }

    public String generateDeviceSecret() {
        byte[] secretBytes = new byte[32];
        new SecureRandom().nextBytes(secretBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(secretBytes);
    }
    @Transactional
    public Map<String, String> registerDevice(
            Long itemId,
            User owner,
            boolean consentGiven) {

        if (owner == null || owner.getId() == null) {
            throw new SecurityException("Please log in first");
        }

        if (!consentGiven) {
            throw new SecurityException(
                    "Owner consent is required for tracking");
        }

        Item item = itemRepository
                .findByIdAndUserId(itemId, owner.getId())
                .orElseThrow(() ->
                        new SecurityException(
                                "Item not found or you do not own this item"));

        if (trackedDeviceRepository.findByItem_Id(itemId).isPresent()) {
            throw new IllegalStateException(
                    "This item already has a registered tracking device");
        }

        String deviceUuid = generateDeviceUuid();
        String deviceSecret = generateDeviceSecret();

        TrackedDevice device = new TrackedDevice();

        device.setDeviceUuid(deviceUuid);
        device.setSecretHash(passwordEncoder.encode(deviceSecret));
        device.setItem(item);
        device.setTrackingEnabled(true);
        device.setConsentGrantedAt(Instant.now());
        device.setRevokedAt(null);

        trackedDeviceRepository.save(device);

        return Map.of(
                "deviceUuid", deviceUuid,
                "deviceSecret", deviceSecret
        );
    }
    @Transactional
    public DeviceLocation saveLocation(
            String deviceUuid,
            String deviceSecret,
            Double latitude,
            Double longitude,
            Double accuracyMeters) {

        TrackedDevice device = trackedDeviceRepository
                .findByDeviceUuid(deviceUuid)
                .orElseThrow(() ->
                        new RuntimeException("Tracked device not found"));
        if (deviceSecret == null ||
                device.getSecretHash() == null ||
                !passwordEncoder.matches(
                        deviceSecret,
                        device.getSecretHash())) {

            throw new SecurityException("Invalid device credentials");
        }

        if (!device.isTrackingEnabled()
                || device.getConsentGrantedAt() == null
                || device.getRevokedAt() != null) {
            throw new RuntimeException(
                    "Tracking is not authorised");
        }

        if (latitude == null || latitude < -90 || latitude > 90
                || longitude == null || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException(
                    "Invalid GPS coordinates");
        }

        DeviceLocation location = new DeviceLocation();

        location.setTrackedDevice(device);
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAccuracyMeters(accuracyMeters);
        location.setRecordedAt(Instant.now());

        device.setLastSeenAt(Instant.now());

        trackedDeviceRepository.save(device);

        return deviceLocationRepository.save(location);
    }

    @Transactional(readOnly = true)
    public Optional<DeviceLocation> getLatestLocation(Long deviceId) {

        return deviceLocationRepository
                .findFirstByTrackedDevice_IdOrderByRecordedAtDesc(deviceId);
    }

    @Transactional(readOnly = true)
    public List<DeviceLocation> getLocationHistory(Long deviceId) {

        return deviceLocationRepository
                .findByTrackedDevice_IdOrderByRecordedAtDesc(deviceId);
    }
}
