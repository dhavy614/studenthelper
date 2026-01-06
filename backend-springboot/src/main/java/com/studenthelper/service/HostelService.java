package com.studenthelper.service;

import com.studenthelper.dto.HostelResponse;
import com.studenthelper.model.Hostel;
import com.studenthelper.model.User;
import com.studenthelper.repository.HostelRepository;
import com.studenthelper.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class HostelService {

    @Autowired
    private HostelRepository hostelRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Get all hostels with filters - matches Node.js getAllHostels
     */
    public List<HostelResponse> getAllHostels(String city, String gender, Double minFees, Double maxFees,
                                               String facilities, String status, String search) {
        List<Hostel> allHostels = hostelRepository.findAll();
        
        return allHostels.stream()
                .filter(h -> {
                    // Status filter
                    if (status != null && !status.isEmpty()) {
                        if (!h.getStatus().name().equalsIgnoreCase(status)) {
                            return false;
                        }
                    } else {
                        // Default: only show active or full
                        if (!h.getStatus().name().equalsIgnoreCase("active") && 
                            !h.getStatus().name().equalsIgnoreCase("full")) {
                            return false;
                        }
                    }
                    
                    // City filter
                    if (city != null && !city.isEmpty() && !h.getCity().equalsIgnoreCase(city)) {
                        return false;
                    }
                    
                    // Gender filter
                    if (gender != null && !gender.isEmpty()) {
                        if (!h.getGender().name().equalsIgnoreCase(gender) && 
                            !h.getGender().name().equalsIgnoreCase("both")) {
                            return false;
                        }
                    }
                    
                    // Fees range filter
                    if (minFees != null && h.getFees() < minFees) {
                        return false;
                    }
                    if (maxFees != null && h.getFees() > maxFees) {
                        return false;
                    }
                    
                    // Facilities filter
                    if (facilities != null && !facilities.isEmpty()) {
                        Map<String, Boolean> facilitiesMap = parseFacilities(h.getFacilitiesJson());
                        String[] facilityList = facilities.split(",");
                        for (String facility : facilityList) {
                            String trimmed = facility.trim();
                            if (!facilitiesMap.getOrDefault(trimmed, false)) {
                                return false;
                            }
                        }
                    }
                    
                    // Search filter
                    if (search != null && !search.isEmpty()) {
                        String searchLower = search.toLowerCase();
                        if (!h.getName().toLowerCase().contains(searchLower) &&
                            !h.getLocation().toLowerCase().contains(searchLower) &&
                            (h.getAddress() == null || !h.getAddress().toLowerCase().contains(searchLower))) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get hostel by ID
     */
    public HostelResponse getHostelById(Long id) {
        Optional<Hostel> hostel = hostelRepository.findById(id);
        if (hostel.isEmpty()) {
            throw new RuntimeException("Hostel not found");
        }
        return convertToResponse(hostel.get());
    }

    /**
     * Get hostels by admin
     */
    public List<HostelResponse> getHostelsByAdmin(Long adminId) {
        List<Hostel> hostels = hostelRepository.findByAdminId(adminId);
        return hostels.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Create hostel with file uploads
     */
    public HostelResponse createHostel(String name, String location, String city, String address,
                                       String gender, Integer totalRooms, Integer availableRooms,
                                       Double fees, String feesPeriod, Double coordinatesLat, Double coordinatesLng,
                                       String description, String rules, String contactNumber, String contactEmail,
                                       MultipartFile[] images, MultipartFile[] videos,
                                       Boolean facilitiesMess, Boolean facilitiesWifi,
                                       Boolean facilitiesLaundry, Boolean facilitiesGym,
                                       Long adminId) throws Exception {
        Optional<User> admin = userRepository.findById(adminId);
        if (admin.isEmpty()) {
            throw new RuntimeException("Admin not found");
        }

        Hostel hostel = new Hostel();
        hostel.setName(name);
        hostel.setLocation(location);
        hostel.setCity(city);
        hostel.setAddress(address);
        hostel.setGender(Hostel.HostelGender.valueOf(gender.toLowerCase()));
        hostel.setTotalRooms(totalRooms);
        hostel.setAvailableRooms(availableRooms);
        hostel.setFees(fees);
        hostel.setFeesPeriod(feesPeriod != null ? feesPeriod : "monthly");
        hostel.setCoordinatesLat(coordinatesLat);
        hostel.setCoordinatesLng(coordinatesLng);
        hostel.setDescription(description);
        hostel.setRules(rules);
        hostel.setContactNumber(contactNumber);
        hostel.setContactEmail(contactEmail);
        hostel.setAdmin(admin.get());
        hostel.setStatus(Hostel.HostelStatus.active);

        // Set facilities
        Map<String, Boolean> facilitiesMap = new HashMap<>();
        facilitiesMap.put("mess", facilitiesMess != null ? facilitiesMess : false);
        facilitiesMap.put("wifi", facilitiesWifi != null ? facilitiesWifi : false);
        facilitiesMap.put("laundry", facilitiesLaundry != null ? facilitiesLaundry : false);
        facilitiesMap.put("gym", facilitiesGym != null ? facilitiesGym : false);
        facilitiesMap.put("library", false);
        facilitiesMap.put("parking", false);
        facilitiesMap.put("security", false);
        facilitiesMap.put("powerBackup", false);
        facilitiesMap.put("waterSupply", false);
        hostel.setFacilitiesJson(objectMapper.writeValueAsString(facilitiesMap));

        // Upload images
        if (images != null && images.length > 0) {
            List<String> imageUrls = cloudinaryService.uploadImages(images);
            hostel.setImages(imageUrls);
        } else {
            hostel.setImages(new ArrayList<>());
        }

        // Upload videos
        if (videos != null && videos.length > 0) {
            List<String> videoUrls = cloudinaryService.uploadVideos(videos);
            hostel.setVideos(videoUrls);
        } else {
            hostel.setVideos(new ArrayList<>());
        }

        Hostel savedHostel = hostelRepository.save(hostel);
        return convertToResponse(savedHostel);
    }

    /**
     * Update hostel with file uploads
     */
    public HostelResponse updateHostel(Long id, String name, String location, String city, String address,
                                      String gender, Integer totalRooms, Integer availableRooms,
                                      Double fees, String feesPeriod, Double coordinatesLat, Double coordinatesLng,
                                      String description, String rules, String contactNumber, String contactEmail,
                                      MultipartFile[] images, MultipartFile[] videos,
                                      String[] existingImages, String[] existingVideos,
                                      Boolean facilitiesMess, Boolean facilitiesWifi,
                                      Boolean facilitiesLaundry, Boolean facilitiesGym,
                                      Long adminId) throws Exception {
        Optional<Hostel> hostelOptional = hostelRepository.findById(id);
        if (hostelOptional.isEmpty()) {
            throw new RuntimeException("Hostel not found");
        }

        Hostel hostel = hostelOptional.get();

        // Verify ownership
        if (!hostel.getAdmin().getId().equals(adminId)) {
            throw new RuntimeException("Unauthorized: You can only update your own hostels");
        }

        // Update fields
        if (name != null) hostel.setName(name);
        if (location != null) hostel.setLocation(location);
        if (city != null) hostel.setCity(city);
        if (address != null) hostel.setAddress(address);
        if (gender != null) hostel.setGender(Hostel.HostelGender.valueOf(gender.toLowerCase()));
        if (totalRooms != null) hostel.setTotalRooms(totalRooms);
        if (availableRooms != null) hostel.setAvailableRooms(availableRooms);
        if (fees != null) hostel.setFees(fees);
        if (feesPeriod != null) hostel.setFeesPeriod(feesPeriod);
        if (coordinatesLat != null) hostel.setCoordinatesLat(coordinatesLat);
        if (coordinatesLng != null) hostel.setCoordinatesLng(coordinatesLng);
        if (description != null) hostel.setDescription(description);
        if (rules != null) hostel.setRules(rules);
        if (contactNumber != null) hostel.setContactNumber(contactNumber);
        if (contactEmail != null) hostel.setContactEmail(contactEmail);

        // Update facilities
        if (facilitiesMess != null || facilitiesWifi != null || facilitiesLaundry != null || facilitiesGym != null) {
            Map<String, Boolean> facilitiesMap = parseFacilities(hostel.getFacilitiesJson());
            if (facilitiesMess != null) facilitiesMap.put("mess", facilitiesMess);
            if (facilitiesWifi != null) facilitiesMap.put("wifi", facilitiesWifi);
            if (facilitiesLaundry != null) facilitiesMap.put("laundry", facilitiesLaundry);
            if (facilitiesGym != null) facilitiesMap.put("gym", facilitiesGym);
            hostel.setFacilitiesJson(objectMapper.writeValueAsString(facilitiesMap));
        }

        // Handle images
        List<String> imageUrls = new ArrayList<>();
        if (existingImages != null) {
            imageUrls.addAll(Arrays.asList(existingImages));
        }
        if (images != null && images.length > 0) {
            List<String> newImageUrls = cloudinaryService.uploadImages(images);
            imageUrls.addAll(newImageUrls);
        }
        if (!imageUrls.isEmpty()) {
            hostel.setImages(imageUrls);
        }

        // Handle videos
        List<String> videoUrls = new ArrayList<>();
        if (existingVideos != null) {
            videoUrls.addAll(Arrays.asList(existingVideos));
        }
        if (videos != null && videos.length > 0) {
            List<String> newVideoUrls = cloudinaryService.uploadVideos(videos);
            videoUrls.addAll(newVideoUrls);
        }
        if (!videoUrls.isEmpty()) {
            hostel.setVideos(videoUrls);
        }

        Hostel updatedHostel = hostelRepository.save(hostel);
        return convertToResponse(updatedHostel);
    }

    /**
     * Update hostel status
     */
    public HostelResponse updateHostelStatus(Long id, String status, Long adminId) {
        Optional<Hostel> hostelOptional = hostelRepository.findById(id);
        if (hostelOptional.isEmpty()) {
            throw new RuntimeException("Hostel not found");
        }

        Hostel hostel = hostelOptional.get();

        // Verify ownership
        if (!hostel.getAdmin().getId().equals(adminId)) {
            throw new RuntimeException("Unauthorized: You can only update your own hostels");
        }

        hostel.setStatus(Hostel.HostelStatus.valueOf(status.toLowerCase()));
        Hostel updatedHostel = hostelRepository.save(hostel);
        return convertToResponse(updatedHostel);
    }

    /**
     * Delete hostel
     */
    public void deleteHostel(Long id, Long adminId) {
        Optional<Hostel> hostelOptional = hostelRepository.findById(id);
        if (hostelOptional.isEmpty()) {
            throw new RuntimeException("Hostel not found");
        }

        Hostel hostel = hostelOptional.get();

        // Verify ownership
        if (!hostel.getAdmin().getId().equals(adminId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own hostels");
        }

        hostelRepository.deleteById(id);
    }

    /**
     * Convert hostel entity to response DTO
     */
    private HostelResponse convertToResponse(Hostel hostel) {
        Map<String, Boolean> facilities = parseFacilities(hostel.getFacilitiesJson());
        
        return new HostelResponse(
                hostel.getId(),
                hostel.getName(),
                hostel.getLocation(),
                hostel.getAddress(),
                hostel.getCity(),
                hostel.getGender().name(),
                hostel.getTotalRooms(),
                hostel.getAvailableRooms(),
                hostel.getFees(),
                hostel.getFeesPeriod(),
                facilities,
                hostel.getDescription(),
                hostel.getRules(),
                Map.of("lat", hostel.getCoordinatesLat(), "lng", hostel.getCoordinatesLng()),
                hostel.getImages() != null ? hostel.getImages() : new ArrayList<>(),
                hostel.getVideos() != null ? hostel.getVideos() : new ArrayList<>(),
                hostel.getStatus().name(),
                hostel.getContactNumber(),
                hostel.getContactEmail(),
                hostel.getMessTimings(),
                hostel.getCurfewTimings(),
                hostel.getVisitorPolicy(),
                hostel.getSecurityDeposit(),
                hostel.getAdmin() != null ? Map.of(
                        "id", hostel.getAdmin().getId(),
                        "name", hostel.getAdmin().getName(),
                        "email", hostel.getAdmin().getEmail(),
                        "phoneNumber", hostel.getAdmin().getPhoneNumber() != null ? hostel.getAdmin().getPhoneNumber() : ""
                ) : null,
                hostel.getCreatedAt(),
                hostel.getUpdatedAt()
        );
    }

    /**
     * Parse facilities JSON string to Map
     */
    private Map<String, Boolean> parseFacilities(String facilitiesJson) {
        if (facilitiesJson == null || facilitiesJson.isEmpty()) {
            Map<String, Boolean> defaultFacilities = new HashMap<>();
            defaultFacilities.put("mess", false);
            defaultFacilities.put("wifi", false);
            defaultFacilities.put("laundry", false);
            defaultFacilities.put("gym", false);
            defaultFacilities.put("library", false);
            defaultFacilities.put("parking", false);
            defaultFacilities.put("security", false);
            defaultFacilities.put("powerBackup", false);
            defaultFacilities.put("waterSupply", false);
            return defaultFacilities;
        }
        try {
            return objectMapper.readValue(facilitiesJson, new TypeReference<Map<String, Boolean>>() {});
        } catch (Exception e) {
            // Return default if parsing fails
            Map<String, Boolean> defaultFacilities = new HashMap<>();
            defaultFacilities.put("mess", false);
            defaultFacilities.put("wifi", false);
            defaultFacilities.put("laundry", false);
            defaultFacilities.put("gym", false);
            return defaultFacilities;
        }
    }
}
