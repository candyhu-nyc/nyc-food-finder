package com.communityfoodfinder.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;

@Entity
@Table(name = "food_resources")
public class FoodResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String borough;
    private String address;
    @Column(name = "zip_code")
    private String zipCode;
    private Double latitude;
    private Double longitude;
    @Column(name = "source_id")
    private String sourceId;
    @Column(name = "source_type")
    private String sourceType;
    private String phone;
    private String days;
    private String hours;
    private String type;


    public FoodResource() {
    }
        public FoodResource(int id, String name, String borough) {
            this.id = id;
            this.name = name;
            this.borough = borough;
        }

        public FoodResource(int id, String name, String borough, String address, String zipCode, Double latitude, Double longitude) {
            this.id = id;
            this.name = name;
            this.borough = borough;
            this.address = address;
            this.zipCode = zipCode;
            this.latitude = latitude;
            this.longitude = longitude;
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

    public void setAddress(String address) {
        this.address = address;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDays() {
        return days;
    }

    public void setDays(String days) {
        this.days = days;
    }

    public String getHours() {
        return hours;
    }

    public void setHours(String hours) {
        this.hours = hours;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
