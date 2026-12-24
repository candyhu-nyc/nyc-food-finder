package com.communityfoodfinder.util;

public class DistanceCalculator {
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final double EARTH_RADIUS = 3958.8;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                 + Math.pow(Math.sin(dLon / 2), 2)
                 * Math.cos(Math.toRadians(lat1))
                 * Math.cos(Math.toRadians(lat2));
        double c = 2 * Math.atan2 (Math.sqrt(a), Math.sqrt(1-a));

        return EARTH_RADIUS * c;
    }
}
