package com.studenthelper.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "hostels")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Hostel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String location;
    
    @Column(nullable = false)
    private String city;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    // Hostel Type
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HostelGender gender;
    
    // Capacity & Availability
    @Column(name = "total_rooms", nullable = false)
    private Integer totalRooms;
    
    @Column(name = "available_rooms", nullable = false)
    private Integer availableRooms;
    
    // Pricing
    @Column(nullable = false)
    private Double fees;
    
    @Column(name = "fees_period")
    private String feesPeriod = "monthly"; // monthly, yearly, semester
    
    // Facilities (stored as JSON string, will be parsed)
    @Column(columnDefinition = "TEXT")
    private String facilitiesJson; // Store as JSON string
    
    // Additional Info
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String rules;
    
    // Location (for map)
    @Column(name = "coordinates_lat", nullable = false)
    private Double coordinatesLat;
    
    @Column(name = "coordinates_lng", nullable = false)
    private Double coordinatesLng;
    
    // Media
    @ElementCollection
    @CollectionTable(name = "hostel_images", joinColumns = @JoinColumn(name = "hostel_id"))
    @Column(name = "image_url")
    private List<String> images;
    
    @ElementCollection
    @CollectionTable(name = "hostel_videos", joinColumns = @JoinColumn(name = "hostel_id"))
    @Column(name = "video_url")
    private List<String> videos;
    
    // Owner (Hostel Admin who created this)
    @ManyToOne
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;
    
    // Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HostelStatus status = HostelStatus.active;
    
    // Contact Info
    @Column(name = "contact_number")
    private String contactNumber;
    
    @Column(name = "contact_email")
    private String contactEmail;
    
    @Column(name = "mess_timings")
    private String messTimings;
    
    @Column(name = "curfew_timings")
    private String curfewTimings;
    
    @Column(name = "visitor_policy")
    private String visitorPolicy;
    
    @Column(name = "security_deposit")
    private Double securityDeposit;
    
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

    public enum HostelGender {
        boys,
        girls,
        both
    }
    
    public enum HostelStatus {
        active,
        inactive,
        full
    }
}
