package com.communityfoodfinder.dto;

import com.communityfoodfinder.model.FoodResource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NearbyFoodResourceDTOTest {

    @Test
    void shouldCopyServiceDetails() {
        FoodResource resource = new FoodResource();
        resource.setLatitude(40.75);
        resource.setLongitude(-73.98);
        resource.setType("Food Pantry");
        resource.setDays("Saturday");
        resource.setHours("10 AM - 2 PM");
        resource.setPhone("212-555-0100");


        NearbyFoodResourceDTO dto =
                new NearbyFoodResourceDTO(resource, 1.5);

        assertEquals("Food Pantry", dto.getType());
        assertEquals("Saturday", dto.getDays());
        assertEquals("10 AM - 2 PM", dto.getHours());
        assertEquals("212-555-0100", dto.getPhone());
        assertEquals(1.5, dto.getDistance(), 0.001);
    }
}