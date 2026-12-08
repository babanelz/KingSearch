
package com.kingsearch.supreme.controller;

import com.kingsearch.supreme.model.DeviceLocation;
import com.kingsearch.supreme.model.User;
import jakarta.servlet.http.HttpSession;
import com.kingsearch.supreme.service.DeviceTrackingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/device-tracking")
public class DeviceTrackingController {

    private final DeviceTrackingService trackingService;

    public DeviceTrackingController(DeviceTrackingService trackingService) {
        this.trackingService = trackingService;
    }
    @PostMapping("/register")
    public ResponseEntity<?> registerDevice(
            @RequestBody RegistrationRequest request,
            HttpSession session) {

        User owner = (User) session.getAttribute("loggedInUser");

        if (owner == null) {
            return ResponseEntity.status(401)
                    .body("Please log in first");
        }

        if (request == null || request.getItemId() == null) {
            return ResponseEntity.badRequest()
                    .body("Item ID is required");
        }

        try {
            var credentials = trackingService.registerDevice(
                    request.getItemId(),
                    owner,
                    request.isConsentGiven()
            );

            return ResponseEntity.ok(credentials);

        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PostMapping("/items/{itemId}/rotate-secret")
    public ResponseEntity<?> rotateDeviceSecret(
            @PathVariable Long itemId,
            HttpSession session) {

        User owner = (User) session.getAttribute("loggedInUser");

        if (owner == null) {
            return ResponseEntity.status(401)
                    .body("Please log in first");
        }

        try {
            var credentials = trackingService.rotateDeviceSecret(
                    itemId, owner);

            return ResponseEntity.ok(credentials);

        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }


    @PostMapping("/{deviceUuid}/location")
    public ResponseEntity<?> updateLocation(
            @PathVariable String deviceUuid,
            @RequestHeader("X-Device-Secret") String deviceSecret,
            @RequestBody LocationRequest request) {

        try {
            DeviceLocation location = trackingService.saveLocation(
                    deviceUuid,
                    deviceSecret,
                    request.getLatitude(),
                    request.getLongitude(),
                    request.getAccuracyMeters()
            );

            return ResponseEntity.ok(location);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }


    @GetMapping("/items/{itemId}/latest")
    public ResponseEntity<?> getLatestLocation(
            @PathVariable Long itemId,
            HttpSession session) {

        User owner = (User) session.getAttribute("loggedInUser");

        if (owner == null) {
            return ResponseEntity.status(401)
                    .body("Please log in first");
        }

        try {
            var latest = trackingService
                    .getLatestLocationForOwner(itemId, owner);

            if (latest.isEmpty()) {
                return ResponseEntity.status(404)
                        .body("No GPS location has been received yet");
            }

            DeviceLocation location = latest.get();

            return ResponseEntity.ok(
                    new LocationResponse(
                            location.getLatitude(),
                            location.getLongitude(),
                            location.getAccuracyMeters(),
                            location.getRecordedAt()
                    )
            );

        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    @GetMapping("/items/{itemId}/history")
    public ResponseEntity<?> getLocationHistory(
            @PathVariable Long itemId,
            HttpSession session) {

        User owner = (User) session.getAttribute("loggedInUser");

        if (owner == null) {
            return ResponseEntity.status(401)
                    .body("Please log in first");
        }

        try {
            List<DeviceLocation> history =
                    trackingService.getLocationHistoryForOwner(
                            itemId, owner);

            List<LocationResponse> result = history.stream()
                    .map(location -> new LocationResponse(
                            location.getLatitude(),
                            location.getLongitude(),
                            location.getAccuracyMeters(),
                            location.getRecordedAt()
                    ))
                    .toList();

            return ResponseEntity.ok(result);

        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    public record LocationResponse(
            Double latitude,
            Double longitude,
            Double accuracyMeters,
            Instant recordedAt
    ) {}


    public static class RegistrationRequest {

        private Long itemId;
        private boolean consentGiven;

        public Long getItemId() {
            return itemId;
        }

        public void setItemId(Long itemId) {
            this.itemId = itemId;
        }

        public boolean isConsentGiven() {
            return consentGiven;
        }

        public void setConsentGiven(boolean consentGiven) {
            this.consentGiven = consentGiven;
        }
    }

    public static class LocationRequest {

        private Double latitude;
        private Double longitude;
        private Double accuracyMeters;

        public Double getLatitude() {
            return latitude;
        }


        public void setLatitude(Double latitude) {
            this.latitude = latitude;
        }

        public Double getLongitude() {
            return longitude;
        }

        public void setLongitude(Double longitude) {
            this.longitude = longitude;
        }

        public Double getAccuracyMeters() {
            return accuracyMeters;
        }

        public void setAccuracyMeters(Double accuracyMeters) {
            this.accuracyMeters = accuracyMeters;
        }
    }
}

