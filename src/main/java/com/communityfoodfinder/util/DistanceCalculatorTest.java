package com.communityfoodfinder.util;

public class DistanceCalculatorTest {
    public static void main(String[] args) {
        double distance = DistanceCalculator.calculateDistance(40.7580, -73.9855,40.7580, -73.9855);

        System.out.println(distance);

        double distance2 = DistanceCalculator.calculateDistance(40.7580,-73.9855, 40.7484, -73.9857);

        System.out.println(distance2);

        double distance3 = DistanceCalculator.calculateDistance(40.7128, -74.0060, 34.0522, -118.2437);

        System.out.println(distance3);

    }

    }
