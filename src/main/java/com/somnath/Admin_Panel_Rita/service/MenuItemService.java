package com.somnath.Admin_Panel_Rita.service;
import com.somnath.Admin_Panel_Rita.model.MenuItem;
import com.somnath.Admin_Panel_Rita.repository.MenuItemRepository;
import com.somnath.Admin_Panel_Rita.dto.MenuItemDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MenuItemService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    public List<MenuItemDto> getAllMenuItems() {
        return menuItemRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    public List<MenuItemDto> getAllBestsellers() {
        return menuItemRepository.findAllByIsBestsellerTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<MenuItemDto> getMenuItemById(Long id) {
        return menuItemRepository.findById(id).map(this::convertToDto);
    }

    @Transactional
    public MenuItemDto createMenuItem(MenuItemDto menuItemDto) {
        MenuItem menuItem = convertToEntity(menuItemDto);
        MenuItem savedItem = menuItemRepository.save(menuItem);
        return convertToDto(savedItem);
    }

    @Transactional
    public Optional<MenuItemDto> updateMenuItem(Long id, MenuItemDto menuItemDto) {
        return menuItemRepository.findById(id)
                .map(existingItem -> {
                    // Update fields from DTO
                    existingItem.setName(menuItemDto.getName());
                    existingItem.setDescription(menuItemDto.getDescription());
                    existingItem.setPrice(menuItemDto.getPrice());
                    existingItem.setCategory(menuItemDto.getCategory());
                    existingItem.setImageUrl(menuItemDto.getImageUrl());
                    existingItem.setAvailable(menuItemDto.isAvailable());
                    existingItem.setIsBestseller(menuItemDto.getIsBestseller());

                    MenuItem updatedItem = menuItemRepository.save(existingItem);
                    return convertToDto(updatedItem);
                });
    }

    @Transactional
    public boolean deleteMenuItem(Long id) {
        return menuItemRepository.findById(id)
                .map(item -> {
                    menuItemRepository.delete(item);
                    return true;
                }).orElse(false);
    }
    @Transactional(readOnly = true)
    public List<MenuItemDto> findRelatedItems(Long menuItemId) {
        MenuItem originalItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new RuntimeException("MenuItem not found with id: " + menuItemId));

        String category = originalItem.getCategory();

        List<MenuItem> relatedEntities = menuItemRepository.findByCategoryAndIdNot(category, menuItemId);

        return relatedEntities.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    private MenuItemDto convertToDto(MenuItem menuItem) {
        MenuItemDto dto = new MenuItemDto();
        dto.setId(menuItem.getId());
        dto.setName(menuItem.getName());
        dto.setDescription(menuItem.getDescription());
        dto.setPrice(menuItem.getPrice());
        dto.setCategory(menuItem.getCategory());
        dto.setImageUrl(menuItem.getImageUrl());
        dto.setAvailable(menuItem.isAvailable());
        dto.setIsBestseller(menuItem.getIsBestseller());
        return dto;
    }
    private MenuItem convertToEntity(MenuItemDto dto) {
        MenuItem menuItem = new MenuItem();
        menuItem.setId(dto.getId());
        menuItem.setName(dto.getName());
        menuItem.setDescription(dto.getDescription());
        menuItem.setPrice(dto.getPrice());
        menuItem.setCategory(dto.getCategory());
        menuItem.setImageUrl(dto.getImageUrl());
        menuItem.setAvailable(dto.isAvailable());
        menuItem.setIsBestseller(dto.getIsBestseller());
        return menuItem;
    }
}