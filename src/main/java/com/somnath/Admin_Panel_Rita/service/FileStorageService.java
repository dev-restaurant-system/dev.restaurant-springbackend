package com.somnath.Admin_Panel_Rita.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID; // To generate unique filenames
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);


    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.static-url-path}")
    private String staticUrlPath;

    public String storeFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
        Path copyLocation = Paths.get(uploadDir + uniqueFileName);

        try {
            Files.createDirectories(copyLocation.getParent());
        } catch (IOException e) {
            logger.error("Could not create upload directory: {}", copyLocation.getParent(), e);
            throw new IOException("Could not create upload directory.", e);
        }

        Files.copy(file.getInputStream(), copyLocation, StandardCopyOption.REPLACE_EXISTING);

        String fileUrl = staticUrlPath + uniqueFileName;
        logger.info("File stored successfully: {} at URL: {}", uniqueFileName, fileUrl);
        return fileUrl;
    }
}