package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.RestaurantDto;
import com.somnath.Admin_Panel_Rita.service.FileStorageService; // Correct import
import com.somnath.Admin_Panel_Rita.service.RestaurantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/restaurant")
public class RestaurantController {

    private static final Logger logger = LoggerFactory.getLogger(RestaurantController.class);

    @Autowired
    private RestaurantService restaurantService;

    @Autowired // Correct: FileStorageService is injected here to handle the file upload directly
    private FileStorageService fileStorageService;

    @GetMapping
    public ResponseEntity<RestaurantDto> getRestaurantDetails() {
        return restaurantService.getRestaurantDetails()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<RestaurantDto> updateRestaurantDetails(@RequestBody RestaurantDto restaurantDto) {
        RestaurantDto updatedDto = restaurantService.updateRestaurantDetails(restaurantDto);
        return ResponseEntity.ok(updatedDto);
    }


    @PostMapping("/upload-image")
    public ResponseEntity<?> handleRestaurantImageUpload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            logger.warn("Restaurant image upload attempt with an empty file.");
            return ResponseEntity.badRequest().body(Map.of("message", "Please select a file to upload."));
        }

        try {
            RestaurantDto updatedRestaurant = restaurantService.updateRestaurantImage(file);
            logger.info("Restaurant image uploaded and assigned successfully: {}", file.getOriginalFilename());
            return ResponseEntity.ok(Map.of("imageUrl", updatedRestaurant.getImageUrl()));

        } catch (IOException e) {
            logger.error("Failed to store restaurant image due to file system error.", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to upload image due to a server error."));
        } catch (RuntimeException e) {
            logger.error("Error during restaurant image update process: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));
        }
    }}