package com.kingsearch.supreme.controller;
import jakarta.servlet.http.HttpSession;
import com.kingsearch.supreme.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
public class UploadController {

    @PostMapping("/upload")
    public ResponseEntity<String> uploadImage(
            @RequestParam("image") MultipartFile image,
            HttpSession session) throws IOException {

        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        if (image == null || image.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please select an image.");
        }

        String contentType = image.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest()
                    .body("Only image files are allowed.");
        }

        String uploadDir =
                System.getProperty("user.dir")
                        + File.separator
                        + "uploads";

        File dir = new File(uploadDir);

        if (!dir.exists() && !dir.mkdirs()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to create upload directory.");
        }

        String extension = "";

        String originalFilename = image.getOriginalFilename();

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf(".")
            ).toLowerCase();
        }

        String filename = UUID.randomUUID() + extension;

        File destination = new File(dir, filename);

        image.transferTo(destination);

        return ResponseEntity.ok(filename);
    }
}
