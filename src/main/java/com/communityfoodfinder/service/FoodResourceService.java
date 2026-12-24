package com.communityfoodfinder.service;
import com.communityfoodfinder.util.DistanceCalculator;
import org.springframework.stereotype.Service;
import com.communityfoodfinder.repository.FoodResourceRepository;
import com.communityfoodfinder.model.FoodResource;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Comparator;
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
    public List<FoodResource> findNearbyResources( double latitude, double longitude, double radius) {
        List<FoodResource> allResources = foodResourceRepository.findAll();
        List<FoodResource> nearbyResources = new ArrayList<>();
        for (FoodResource resource : allResources) {
            double distance = DistanceCalculator.calculateDistance(
                    latitude,
                    longitude,
                    resource.getLatitude(),
                    resource.getLongitude()
            );

            if (distance <= radius) {
                nearbyResources.add(resource);
            }
        }

        nearbyResources.sort(Comparator.comparingDouble(
                resource -> DistanceCalculator.calculateDistance(
                        latitude,
                        longitude,
                        resource.getLatitude(),
                        resource.getLongitude()
                )));

        return nearbyResources;

    }
}
