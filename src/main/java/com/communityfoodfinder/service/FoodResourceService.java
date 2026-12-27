package com.communityfoodfinder.service;
import com.communityfoodfinder.util.DistanceCalculator;
import org.springframework.stereotype.Service;
import com.communityfoodfinder.repository.FoodResourceRepository;
import com.communityfoodfinder.model.FoodResource;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.communityfoodfinder.dto.NearbyFoodResourceDTO;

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
    public List<NearbyFoodResourceDTO> findNearbyResources( double latitude, double longitude, double radius) {
        List<FoodResource> allResources = foodResourceRepository.findAll();
        List<NearbyFoodResourceDTO> nearbyResources = new ArrayList<>();
        for (FoodResource resource : allResources) {
            double distance = DistanceCalculator.calculateDistance(
                    latitude,
                    longitude,
                    resource.getLatitude(),
                    resource.getLongitude()
            );

            if (distance <= radius) {
                NearbyFoodResourceDTO dto = new NearbyFoodResourceDTO(resource, distance);
                nearbyResources.add(dto);
            }
        }

        nearbyResources.sort(Comparator.comparingDouble(NearbyFoodResourceDTO::getDistance));

        return nearbyResources;

    }
}
