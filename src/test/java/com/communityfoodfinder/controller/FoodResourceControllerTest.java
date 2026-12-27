package com.communityfoodfinder.controller;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.communityfoodfinder.service.FoodResourceService;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(FoodResourceController.class)
public class FoodResourceControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private FoodResourceService foodResourceService;

    @Test
    void shouldReturnBadRequestWhenLatitudeIsInvalid() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "999")
                        .param("longitude", "-73.9855")
                        .param("radius", "3"))
                .andExpect(status().isBadRequest());


    }

    @Test
    void shouldReturnBadRequestWhenLongitudeIsInvalid() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "999")
                        .param("radius", "3"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenRadiusIsNegative() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "-73.9855")
                        .param("radius", "-5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenRadiusExceedsMaximum() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "-73.9855")
                        .param("radius", "100000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnOkWhenParametersAreValid() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "-73.9855")
                        .param("radius", "3"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectRadiusBelowMinimum() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "-73.9855")
                        .param("radius", "0.09"))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shouldAcceptMinimumRadius() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "-73.9855")
                        .param("radius", "0.1"))
                .andExpect(status().isOk());
    }

    @Test
     void shouldAcceptMaximumRadius() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "-73.9855")
                        .param("radius", "25"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectRadiusAboveMaximum() throws Exception {
        mockMvc.perform(get("/resources/nearby")
                        .param("latitude", "40.7580")
                        .param("longitude", "-73.9855")
                        .param("radius", "25.01"))
                .andExpect(status().isBadRequest());

    }

}