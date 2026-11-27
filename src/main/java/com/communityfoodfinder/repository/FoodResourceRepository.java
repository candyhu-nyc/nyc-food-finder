package com.communityfoodfinder.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.communityfoodfinder.model.FoodResource;
import java.util.List;

public interface FoodResourceRepository
        extends JpaRepository<FoodResource, Integer> {

    List<FoodResource> findByBorough(String borough);
}
