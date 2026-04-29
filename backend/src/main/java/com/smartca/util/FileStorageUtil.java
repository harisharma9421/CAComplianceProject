package com.smartca.util;

import com.smartca.config.AppProperties;
import com.smartca.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileStorageUtil {

    private final AppProperties appProperties;

    public StoredFile store(MultipartFile file, UUID tenantId, UUID clientId) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        try {
            String ext = getExtension(file.getOriginalFilename());
            String storedName = UUID.randomUUID() + (ext.isBlank() ? "" : "." + ext);
            Path dir = Paths.get(appProperties.getStorage().getBasePath(),
                    tenantId.toString(), clientId.toString());
            Files.createDirectories(dir);
            Path target = dir.resolve(storedName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String checksum = sha256(Files.readAllBytes(target));

            return StoredFile.builder()
                    .storagePath(target.toString())
                    .originalFilename(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .checksum(checksum)
                    .build();
        } catch (IOException ex) {
            log.error("Failed to store file", ex);
            throw new BadRequestException("Failed to store file: " + ex.getMessage());
        }
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return (dot >= 0) ? filename.substring(dot + 1) : "";
    }

    private String sha256(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception ex) {
            return null;
        }
    }

    @lombok.Data
    @lombok.Builder
    public static class StoredFile {
        private String storagePath;
        private String originalFilename;
        private String contentType;
        private Long size;
        private String checksum;
    }
}
