package com.studenthelper.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private String category; // books, electronics, furniture, clothing, other
    
    @Column
    private String subcategory;
    
    @Column(nullable = false)
    private Double price;
    
    @Column
    private Boolean negotiable = false;
    
    @Column(name = "`condition`", nullable = false)
    private String condition; // new, like-new, good, fair, poor
    
    @Column(nullable = false)
    private String city;
    
    @Column
    private String location;
    
    // Media
    @ElementCollection
    @CollectionTable(name = "item_images", joinColumns = @JoinColumn(name = "item_id"))
    @Column(name = "image_url")
    private List<String> images;
    
    // Seller (Student who posted this item)
    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;
    
    // Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status = ItemStatus.available;
    
    // Additional Info
    @Column
    private String brand;
    
    @Column
    private String model;
    
    @Column
    private Integer year;
    
    // Contact preference
    @Column(name = "contact_method")
    private String contactMethod = "chat"; // chat, phone, both
    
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

    public enum ItemStatus {
        available,
        sold,
        reserved
    }
}
