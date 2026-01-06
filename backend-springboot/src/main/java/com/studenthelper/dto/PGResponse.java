package com.studenthelper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PGResponse {
    private Long _id;
    private Long id;
    private String title;
    private String location;
    private String city;
    private String collegeName;
    private String sharingType;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer floorNumber;
    private Double price;
    private Double securityDeposit;
    private Double maintenance;
    private Boolean ac;
    private Boolean furnished;
    private Boolean ownerOnFirstFloor;
    private Boolean foodAvailable;
    private Boolean powerBackup;
    private Boolean parking;
    private String waterSupply;
    private String preferredTenant;
    private LocalDate availabilityDate;
    private String nearbyLandmarks;
    private String instructions;
    private Map<String, Double> coordinates;
    private List<String> images;
    private List<String> videos;
    private String status;
    private Integer rentalPeriod;
    private LocalDateTime soldDate;
    private LocalDateTime rentalStartDate;
    private LocalDateTime rentalEndDate;
    private Double distanceToCollege;
    private Map<String, Object> broker;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public PGResponse(Long id, String title, String location, String city, String collegeName,
                      String sharingType, Integer bedrooms, Integer bathrooms, Integer floorNumber,
                      Double price, Double securityDeposit, Double maintenance,
                      Boolean ac, Boolean furnished, Boolean ownerOnFirstFloor,
                      Boolean foodAvailable, Boolean powerBackup, Boolean parking,
                      String waterSupply, String preferredTenant, LocalDate availabilityDate,
                      String nearbyLandmarks, String instructions,
                      Map<String, Double> coordinates, List<String> images, List<String> videos,
                      String status, Integer rentalPeriod, LocalDateTime soldDate,
                      LocalDateTime rentalStartDate, LocalDateTime rentalEndDate,
                      Double distanceToCollege, Map<String, Object> broker,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        this._id = id;
        this.id = id;
        this.title = title;
        this.location = location;
        this.city = city;
        this.collegeName = collegeName;
        this.sharingType = sharingType;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.floorNumber = floorNumber;
        this.price = price;
        this.securityDeposit = securityDeposit;
        this.maintenance = maintenance;
        this.ac = ac;
        this.furnished = furnished;
        this.ownerOnFirstFloor = ownerOnFirstFloor;
        this.foodAvailable = foodAvailable;
        this.powerBackup = powerBackup;
        this.parking = parking;
        this.waterSupply = waterSupply;
        this.preferredTenant = preferredTenant;
        this.availabilityDate = availabilityDate;
        this.nearbyLandmarks = nearbyLandmarks;
        this.instructions = instructions;
        this.coordinates = coordinates;
        this.images = images;
        this.videos = videos;
        this.status = status;
        this.rentalPeriod = rentalPeriod;
        this.soldDate = soldDate;
        this.rentalStartDate = rentalStartDate;
        this.rentalEndDate = rentalEndDate;
        this.distanceToCollege = distanceToCollege;
        this.broker = broker;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
