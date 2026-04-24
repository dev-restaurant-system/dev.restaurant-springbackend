package com.somnath.Admin_Panel_Rita.repository;

import com.somnath.Admin_Panel_Rita.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; // Needed for findAllByIsBestsellerTrue

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findAllByIsBestsellerTrue();

    List<MenuItem> findByCategory(String category);
    List<MenuItem> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String nameQuery, String descQuery);
    List<MenuItem> findByCategoryAndIdNot(String category, Long id);

}