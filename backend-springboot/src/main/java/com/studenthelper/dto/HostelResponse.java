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
public class HostelResponse {
    private Long _id;
    private Long id;
    private String name;
    private String location;
    private String address;
    private String city;
    private String gender;
    private Integer totalRooms;
    private Integer availableRooms;
    private Double fees;
    private String feesPeriod;
    private Map<String, Boolean> facilities;
    private String description;
    private String rules;
    private Map<String, Double> coordinates;
    private List<String> images;
    private List<String> videos;
    private String status;
    private String contactNumber;
    private String contactEmail;
    private String messTimings;
    private String curfewTimings;
    private String visitorPolicy;
    private Double securityDeposit;
    private Map<String, Object> admin;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public HostelResponse(Long id, String name, String location, String address, String city, String gender,
                         Integer totalRooms, Integer availableRooms, Double fees, String feesPeriod,
                         Map<String, Boolean> facilities, String description, String rules,
                         Map<String, Double> coordinates, List<String> images, List<String> videos,
                         String status, String contactNumber, String contactEmail,
                         String messTimings, String curfewTimings, String visitorPolicy, Double securityDeposit,
                         Map<String, Object> admin, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this._id = id;
        this.id = id;
        this.name = name;
        this.location = location;
        this.address = address;
        this.city = city;
        this.gender = gender;
        this.totalRooms = totalRooms;
        this.availableRooms = availableRooms;
        this.fees = fees;
        this.feesPeriod = feesPeriod;
        this.facilities = facilities;
        this.description = description;
        this.rules = rules;
        this.coordinates = coordinates;
        this.images = images;
        this.videos = videos;
        this.status = status;
        this.contactNumber = contactNumber;
        this.contactEmail = contactEmail;
        this.messTimings = messTimings;
        this.curfewTimings = curfewTimings;
        this.visitorPolicy = visitorPolicy;
        this.securityDeposit = securityDeposit;
        this.admin = admin;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
