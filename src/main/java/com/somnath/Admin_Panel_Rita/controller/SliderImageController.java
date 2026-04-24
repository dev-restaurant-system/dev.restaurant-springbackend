package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.SliderImageDto;
import com.somnath.Admin_Panel_Rita.service.FileStorageService;
import com.somnath.Admin_Panel_Rita.service.SliderImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/slider-images")
public class SliderImageController {

    private static final Logger logger = LoggerFactory.getLogger(SliderImageController.class);

    @Autowired
    private SliderImageService sliderImageService;

    @Autowired
    private FileStorageService fileStorageService; // Keep this for file storage operations

    @GetMapping // Maps to GET /api/admin/slider-images
    public ResponseEntity<List<SliderImageDto>> getAllSliderImages() {
        logger.info("GET /api/admin/slider-images request received.");
        List<SliderImageDto> images = sliderImageService.getAllSliderImages();
        return ResponseEntity.ok(images);
    }

    @PostMapping
    public ResponseEntity<SliderImageDto> createSliderImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam("displayOrder") int displayOrder,
            @RequestParam(value = "actionUrl", required = false) String actionUrl) throws IOException {

        if (file.isEmpty()) {
            logger.warn("Slider image creation attempt with an empty file.");
            return ResponseEntity.badRequest().body(null); // Or return a specific error DTO
        }

        try {
            SliderImageDto newImage = sliderImageService.createSliderImage(file, title, displayOrder, actionUrl);
            logger.info("Successfully created new slider image: {}", newImage.getTitle());
            return ResponseEntity.status(HttpStatus.CREATED).body(newImage);

        } catch (IOException e) {
            logger.error("Failed to store the uploaded file for slider image.", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null); // Return appropriate error
        } catch (Exception e) {
            logger.error("An unexpected error occurred during slider image creation.", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null); // Return appropriate error
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<SliderImageDto> updateSliderImage(@PathVariable Long id, @RequestBody SliderImageDto sliderImageDto) {
        logger.info("PUT /api/admin/slider-images/{} request received.", id);
        return sliderImageService.updateSliderImage(id, sliderImageDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSliderImage(@PathVariable Long id) {
        logger.info("DELETE /api/admin/slider-images/{} request received.", id);
        boolean deleted = sliderImageService.deleteSliderImage(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}