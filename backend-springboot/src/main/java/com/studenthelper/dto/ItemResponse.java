package com.studenthelper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemResponse {
    private Long _id;
    private Long id;
    private String title;
    private String description;
    private String category;
    private String subcategory;
    private Double price;
    private Boolean negotiable;
    private String condition;
    private String city;
    private String location;
    private List<String> images;
    private String status;
    private String brand;
    private String model;
    private Integer year;
    private String contactMethod;
    private Map<String, Object> seller;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public ItemResponse(Long id, String title, String description, String category, String subcategory,
                       Double price, Boolean negotiable, String condition, String city, String location,
                       List<String> images, String status, String brand, String model, Integer year,
                       String contactMethod, Map<String, Object> seller,
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this._id = id;
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.subcategory = subcategory;
        this.price = price;
        this.negotiable = negotiable;
        this.condition = condition;
        this.city = city;
        this.location = location;
        this.images = images;
        this.status = status;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.contactMethod = contactMethod;
        this.seller = seller;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
