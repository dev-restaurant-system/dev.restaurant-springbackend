package com.somnath.Admin_Panel_Rita.repository;

import com.somnath.Admin_Panel_Rita.model.SliderImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SliderImageRepository extends JpaRepository<SliderImage, Long> {
    List<SliderImage> findAllByOrderByDisplayOrderAsc();
}