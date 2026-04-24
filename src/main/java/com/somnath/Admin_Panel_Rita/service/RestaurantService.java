package com.somnath.Admin_Panel_Rita.service;

import com.somnath.Admin_Panel_Rita.model.Restaurant;
import com.somnath.Admin_Panel_Rita.repository.RestaurantRepository;
import com.somnath.Admin_Panel_Rita.dto.RestaurantDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class RestaurantService {
    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private RestaurantRepository restaurantRepository;

    private final Long SINGLE_RESTAURANT_ID = 1L;

    public Optional<RestaurantDto> getRestaurantDetails() {
        return restaurantRepository.findById(SINGLE_RESTAURANT_ID)
                .map(this::convertToDto);
    }


    @Transactional
    public RestaurantDto updateRestaurantDetails(RestaurantDto restaurantDto) {
        // This logic correctly finds or creates a new restaurant instance
        Restaurant restaurant = restaurantRepository.findById(SINGLE_RESTAURANT_ID)
                .orElseGet(Restaurant::new);

        restaurant.setName(restaurantDto.getName());
        restaurant.setAddress(restaurantDto.getAddress());
        restaurant.setPhone(restaurantDto.getPhone());
        restaurant.setDescription(restaurantDto.getDescription());

        restaurant.setOpen(restaurantDto.isOpen());
        restaurant.setOpeningTime(restaurantDto.getOpeningTime());

        if (restaurantDto.getImageUrl() != null) {
            restaurant.setImageUrl(restaurantDto.getImageUrl());
        }

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return convertToDto(savedRestaurant);
    }

    @Transactional
    public RestaurantDto updateRestaurantImage(MultipartFile file) throws IOException {
        String imageUrl = fileStorageService.storeFile(file);

        Restaurant restaurant = restaurantRepository.findById(SINGLE_RESTAURANT_ID)
                .orElseThrow(() -> new RuntimeException("Restaurant details not found. Please create them before uploading an image."));

        restaurant.setImageUrl(imageUrl);

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return convertToDto(savedRestaurant);
    }

    private RestaurantDto convertToDto(Restaurant restaurant) {
        RestaurantDto dto = new RestaurantDto();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setAddress(restaurant.getAddress());
        dto.setPhone(restaurant.getPhone());
        dto.setDescription(restaurant.getDescription());
        dto.setImageUrl(restaurant.getImageUrl());

        dto.setOpen(restaurant.isOpen());
        dto.setOpeningTime(restaurant.getOpeningTime());

        return dto;
    }
}
