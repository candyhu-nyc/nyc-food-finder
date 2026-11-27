package com.communityfoodfinder.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "food_resources")
public class FoodResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String borough;

    public FoodResource() {
    }
        public FoodResource(int id, String name, String borough) {
            this.id = id;
            this.name = name;
            this.borough = borough;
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


}
