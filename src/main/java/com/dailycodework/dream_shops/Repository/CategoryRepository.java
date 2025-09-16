package com.dailycodework.dream_shops.Repository;

import com.dailycodework.dream_shops.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {
   Category findByName(String name);

    boolean existsByName(String name);
}
