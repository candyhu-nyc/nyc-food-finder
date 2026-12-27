package com.communityfoodfinder.dto;
import com.communityfoodfinder.model.FoodResource;


public class NearbyFoodResourceDTO {
    private int id;
    private String name;
    private String borough;
    private String address;
    private String zipCode;
    private double latitude;
    private double longitude;
    private double distance;
    private String type;
    private String phone;
    private String days;
    private String hours;


    public NearbyFoodResourceDTO (FoodResource resource, double distance) {
        this.id = resource.getId();
        this.name = resource.getName();
        this.borough = resource.getBorough();
        this.address = resource.getAddress();
        this.zipCode = resource.getZipCode();
        this.latitude = resource.getLatitude();
        this.longitude = resource.getLongitude();
        this.distance = distance;
        this.type = resource.getType();
        this.phone = resource.getPhone();
        this.days = resource.getDays();
        this.hours = resource.getHours();

    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBorough() {
        return borough;
    }

    public String getAddress() {
        return address;
    }

    public String getZipCode() {
        return zipCode;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getDistance() {
        return distance;
    }

    public String getType() {
        return type;
    }

    public String getPhone() {
        return phone;
    }

    public String getDays() {
        return days;
    }

    public String getHours() {
        return hours;
    }
}
