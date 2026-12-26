package com.communityfoodfinder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CommunityFoodFinderApplication {

	public static void main(String[] args) {
		SpringApplication.run(CommunityFoodFinderApplication.class, args);
	}

}
