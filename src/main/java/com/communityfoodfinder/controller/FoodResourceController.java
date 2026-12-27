package com.communityfoodfinder.controller;
import com.communityfoodfinder.dto.NearbyFoodResourceDTO;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import com.communityfoodfinder.model.FoodResource;
import com.communityfoodfinder.repository.FoodResourceRepository;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import com.communityfoodfinder.service.FoodResourceService;

@RestController
public class FoodResourceController {

    private final FoodResourceService foodResourceService;

    public FoodResourceController(FoodResourceService foodResourceService) {
        this.foodResourceService = foodResourceService;
    }

    @GetMapping("/resources")
    public List<FoodResource> hello(
            @RequestParam(required = false) String borough) {
        return foodResourceService.getResources(borough);
    }

    @GetMapping("/resources/nearby")
    public List<NearbyFoodResourceDTO> findNearbyResources(
            @RequestParam("latitude")
            @DecimalMin("-90")
            @DecimalMax("90")
            double latitude,
            @RequestParam("longitude")
            @DecimalMin("-180")
            @DecimalMax("180")
            double longitude,
            @RequestParam("radius")
            @DecimalMin("0.1")
            @DecimalMax("25")
            double radius
            ) {

        return foodResourceService.findNearbyResources(latitude, longitude, radius);
    }



}
