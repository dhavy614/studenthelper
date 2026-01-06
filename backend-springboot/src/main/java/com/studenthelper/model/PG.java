package com.studenthelper.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "pgs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PG {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false)
    private String location;
    
    @Column(nullable = false)
    private String city;
    
    @Column(name = "college_name", nullable = false)
    private String collegeName;
    
    // Property Details
    @Column(name = "sharing_type", nullable = false)
    private String sharingType; // single, double, triple, quad
    
    @Column(nullable = false)
    private Integer bedrooms;
    
    @Column(nullable = false)
    private Integer bathrooms;
    
    @Column(name = "floor_number")
    private Integer floorNumber = 0;
    
    // Pricing
    @Column(nullable = false)
    private Double price;
    
    @Column(name = "security_deposit")
    private Double securityDeposit = 0.0;
    
    @Column
    private Double maintenance = 0.0;
    
    // Facilities (Boolean)
    @Column(name = "ac")
    private Boolean ac = false;
    
    @Column(name = "furnished")
    private Boolean furnished = false;
    
    @Column(name = "owner_on_first_floor")
    private Boolean ownerOnFirstFloor = false;
    
    @Column(name = "food_available")
    private Boolean foodAvailable = false;
    
    @Column(name = "power_backup")
    private Boolean powerBackup = false;
    
    @Column(name = "parking")
    private Boolean parking = false;
    
    @Column(name = "water_supply")
    private String waterSupply = ""; // 24x7, timing, limited, ''
    
    // Additional Info
    @Column(name = "preferred_tenant")
    private String preferredTenant = ""; // student, working, both, ''
    
    @Column(name = "availability_date")
    private LocalDate availabilityDate;
    
    @Column(name = "nearby_landmarks", columnDefinition = "TEXT")
    private String nearbyLandmarks;
    
    @Column(columnDefinition = "TEXT")
    private String instructions; // Combined instructions/rules
    
    // Location (for map)
    @Column(name = "coordinates_lat", nullable = false)
    private Double coordinatesLat;
    
    @Column(name = "coordinates_lng", nullable = false)
    private Double coordinatesLng;
    
    // Distance to college (in kilometers)
    @Column(name = "distance_to_college")
    private Double distanceToCollege = 0.0;
    
    // Media
    @ElementCollection
    @CollectionTable(name = "pg_images", joinColumns = @JoinColumn(name = "pg_id"))
    @Column(name = "image_url")
    private List<String> images;
    
    @ElementCollection
    @CollectionTable(name = "pg_videos", joinColumns = @JoinColumn(name = "pg_id"))
    @Column(name = "video_url")
    private List<String> videos;
    
    // Owner (Broker who created this PG)
    @ManyToOne
    @JoinColumn(name = "broker_id", nullable = false)
    private User broker;
    
    // Status
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PGStatus status = PGStatus.available;
    
    // Rental period (in months) - for onRent status
    @Column(name = "rental_period")
    private Integer rentalPeriod;
    
    // Sold date (when marked as sold)
    @Column(name = "sold_date")
    private LocalDateTime soldDate;
    
    // Rental start date (when marked as onRent)
    @Column(name = "rental_start_date")
    private LocalDateTime rentalStartDate;
    
    // Rental end date (calculated from rentalStartDate + rentalPeriod)
    @Column(name = "rental_end_date")
    private LocalDateTime rentalEndDate;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum PGStatus {
        available,
        sold,
        onRent
    }
}
