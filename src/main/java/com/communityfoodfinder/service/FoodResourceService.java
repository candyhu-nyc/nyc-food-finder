package com.communityfoodfinder.service;
import org.springframework.stereotype.Service;
import com.communityfoodfinder.repository.FoodResourceRepository;
import com.communityfoodfinder.model.FoodResource;
import java.util.List;

@Service
public class FoodResourceService {
    private final FoodResourceRepository foodResourceRepository;

    public FoodResourceService(FoodResourceRepository foodResourceRepository) {
        this.foodResourceRepository = foodResourceRepository;
    }

    public List<FoodResource> getResources(String borough) {

        if (borough == null) {
            return foodResourceRepository.findAll();
        } else {
            return foodResourceRepository.findByBorough(borough);
        }
    }
}
