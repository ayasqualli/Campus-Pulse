
package com.campusepulse.campus_pulse.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.io.InputStream;
import java.util.Map;

@Service
public class FileStorageService {
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final Path uploadDirectory = Paths.get("uploads");


    public String storeFile(MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size must not exceed 10 MB");
        }

        // Read the actual file content
        byte[] fileBytes = file.getBytes();

        // Detect the real image format
        String extension = detectImageExtension(fileBytes);

        // Generate a safe, unique filename
        String filename = UUID.randomUUID() + extension;

        // Create uploads folder if it doesn't exist
        Files.createDirectories(uploadDirectory);

        // Save the image
        Path destination = uploadDirectory.resolve(filename);
        Files.write(destination, fileBytes);

        return "/uploads/" + filename;
    }


    private String detectImageExtension(byte[] bytes) {

        // JPEG signature
        if (bytes.length >= 3 &&
                (bytes[0] & 0xFF) == 0xFF &&
                (bytes[1] & 0xFF) == 0xD8 &&
                (bytes[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }

        // PNG signature
        if (bytes.length >= 8 &&
                (bytes[0] & 0xFF) == 0x89 &&
                bytes[1] == 0x50 &&
                bytes[2] == 0x4E &&
                bytes[3] == 0x47 &&
                bytes[4] == 0x0D &&
                bytes[5] == 0x0A &&
                bytes[6] == 0x1A &&
                bytes[7] == 0x0A) {
            return ".png";
        }

        // WEBP signature
        if (bytes.length >= 12 &&
                bytes[0] == 'R' &&
                bytes[1] == 'I' &&
                bytes[2] == 'F' &&
                bytes[3] == 'F' &&
                bytes[8] == 'W' &&
                bytes[9] == 'E' &&
                bytes[10] == 'B' &&
                bytes[11] == 'P') {
            return ".webp";
        }

        throw new IllegalArgumentException(
                "The uploaded file is not a valid JPG, PNG, or WEBP image"
        );
    }

}
