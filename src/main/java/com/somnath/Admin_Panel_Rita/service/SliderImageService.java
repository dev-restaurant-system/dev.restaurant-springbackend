package com.somnath.Admin_Panel_Rita.service;

import com.somnath.Admin_Panel_Rita.dto.SliderImageDto;
import com.somnath.Admin_Panel_Rita.model.SliderImage;
import com.somnath.Admin_Panel_Rita.repository.SliderImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile; // Import MultipartFile

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SliderImageService {

    @Autowired
    private SliderImageRepository sliderImageRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public List<SliderImageDto> getAllSliderImages() {
        return sliderImageRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<SliderImageDto> getSliderImageById(Long id) {
        return sliderImageRepository.findById(id).map(this::convertToDto);
    }

    @Transactional
    public SliderImageDto createSliderImage(MultipartFile file, String title, int displayOrder, String actionUrl) throws IOException {
        String imageUrl = fileStorageService.storeFile(file);
        SliderImage newImage = new SliderImage();
        newImage.setTitle(title);
        newImage.setImageUrl(imageUrl);
        newImage.setDisplayOrder(displayOrder);
        newImage.setActionUrl(actionUrl);
        SliderImage savedImage = sliderImageRepository.save(newImage);
        return convertToDto(savedImage);
    }

    @Transactional
    public Optional<SliderImageDto> updateSliderImage(Long id, SliderImageDto sliderImageDto) {
        return sliderImageRepository.findById(id)
                .map(existingImage -> {
                    existingImage.setImageUrl(sliderImageDto.getImageUrl());
                    existingImage.setDisplayOrder(sliderImageDto.getDisplayOrder());
                    existingImage.setTitle(sliderImageDto.getTitle());
                    existingImage.setActionUrl(sliderImageDto.getActionUrl());
                    SliderImage updatedImage = sliderImageRepository.save(existingImage);
                    return convertToDto(updatedImage);
                });
    }

    @Transactional
    public boolean deleteSliderImage(Long id) {
        return sliderImageRepository.findById(id)
                .map(image -> {
                    sliderImageRepository.delete(image);
                    return true;
                }).orElse(false);
    }

    private SliderImageDto convertToDto(SliderImage image) {
        SliderImageDto dto = new SliderImageDto();
        dto.setId(image.getId());
        dto.setTitle(image.getTitle());
        dto.setImageUrl(image.getImageUrl());
        dto.setDisplayOrder(image.getDisplayOrder());
        dto.setActionUrl(image.getActionUrl());
        return dto;
    }

    private SliderImage convertToEntity(SliderImageDto dto) {
        SliderImage sliderImage = new SliderImage();
        sliderImage.setId(dto.getId());
        sliderImage.setImageUrl(dto.getImageUrl());
        sliderImage.setDisplayOrder(dto.getDisplayOrder());
        sliderImage.setTitle(dto.getTitle());
        sliderImage.setActionUrl(dto.getActionUrl());
        return sliderImage;
    }
}