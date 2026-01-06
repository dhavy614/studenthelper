package com.studenthelper.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;
    
    @Column(nullable = false)
    private String city;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;
    
    // Student-specific fields
    @Column(name = "college_name")
    private String collegeName;
    
    // College location (for students) - stored as JSON in MySQL
    @Column(name = "college_location_lat")
    private Double collegeLocationLat;
    
    @Column(name = "college_location_lng")
    private Double collegeLocationLng;
    
    @Column(name = "college_location_address", columnDefinition = "TEXT")
    private String collegeLocationAddress;
    
    // Working address (for working professionals)
    @Column(name = "working_address", columnDefinition = "TEXT")
    private String workingAddress;
    
    @Column(name = "working_location_lat")
    private Double workingLocationLat;
    
    @Column(name = "working_location_lng")
    private Double workingLocationLng;
    
    @Column(name = "working_location_address", columnDefinition = "TEXT")
    private String workingLocationAddress;
    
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

    public enum UserRole {
        student,
        broker,
        hostelAdmin
    }

    
}
