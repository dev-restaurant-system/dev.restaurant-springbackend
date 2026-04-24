// --- main\java\com\somnath\Admin_Panel_Rita\controller\PublicRestaurantController.java ---
package com.somnath.Admin_Panel_Rita.controller;

import com.somnath.Admin_Panel_Rita.dto.MenuItemDto;
import com.somnath.Admin_Panel_Rita.dto.RestaurantDto;
import com.somnath.Admin_Panel_Rita.dto.SliderImageDto;
import com.somnath.Admin_Panel_Rita.service.MenuItemService;
import com.somnath.Admin_Panel_Rita.service.RestaurantService;
import com.somnath.Admin_Panel_Rita.service.SliderImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController

@RequestMapping("/api/public/restaurants")
public class PublicRestaurantController {

    @Autowired
    private RestaurantService restaurantService;
    @Autowired
    private SliderImageService sliderImageService;

    @Autowired
    private MenuItemService menuItemService;

    @GetMapping
    public ResponseEntity<List<RestaurantDto>> getAllPublicRestaurantList(){
        return restaurantService.getRestaurantDetails()
                .map(restaurantDto -> ResponseEntity.ok(Collections.singletonList(restaurantDto)))
                .orElseGet(() -> ResponseEntity.ok(Collections.emptyList()));
    }

    @GetMapping("/details")
    public ResponseEntity<RestaurantDto>getPublicRestaurantDetails() { // <--- FIXED: REMOVED @PathVariable
        return restaurantService.getRestaurantDetails()
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }

    @GetMapping("/menu")
    public ResponseEntity<List<MenuItemDto>> getPublicRestaurantMenu() { // <--- FIXED: REMOVED @PathVariable
        List<MenuItemDto> menuItems = menuItemService.getAllMenuItems();
        return ResponseEntity.ok(menuItems);
    }

    @GetMapping("/bestsellers")
    public ResponseEntity<List<MenuItemDto>> getPublicBestsellers() {
        List<MenuItemDto> bestsellers = menuItemService.getAllBestsellers(); // Needs new method in MenuItemService
        return ResponseEntity.ok(bestsellers);
    }

    @GetMapping("/slider-images")
    public ResponseEntity<List<SliderImageDto>> getPublicSliderImages() {
        List<SliderImageDto> sliderImages = sliderImageService.getAllSliderImages();
        return ResponseEntity.ok(sliderImages);
    }
    @GetMapping("/menu-items/{menuItemId}/related") // Note the new path
    public ResponseEntity<List<MenuItemDto>> getRelatedItems(@PathVariable Long menuItemId) {
        List<MenuItemDto> relatedItems = menuItemService.findRelatedItems(menuItemId);
        return ResponseEntity.ok(relatedItems);
    }
}