package com.studenthelper.service;

import com.studenthelper.dto.PGResponse;
import com.studenthelper.model.PG;
import com.studenthelper.model.User;
import com.studenthelper.repository.PGRepository;
import com.studenthelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PGService {

    @Autowired
    private PGRepository pgRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    /**
     * Create a new PG listing with file uploads
     */
    public PGResponse createPG(String title, String location, String city, String collegeName,
                               String sharingType, Integer bedrooms, Integer bathrooms, Integer floorNumber,
                               Double price, Double securityDeposit, Double maintenance,
                               Double coordinatesLat, Double coordinatesLng,
                               String preferredTenant, String instructions, String nearbyLandmarks,
                               String availabilityDate,
                               Boolean ac, Boolean furnished, Boolean ownerOnFirstFloor,
                               Boolean foodAvailable, Boolean powerBackup, Boolean parking,
                               String waterSupply,
                               MultipartFile[] images, MultipartFile[] videos,
                               Long brokerId) throws Exception {
        Optional<User> broker = userRepository.findById(brokerId);
        if (broker.isEmpty()) {
            throw new RuntimeException("Broker not found");
        }

        PG pg = new PG();
        pg.setTitle(title);
        pg.setLocation(location);
        pg.setCity(city);
        pg.setCollegeName(collegeName);
        pg.setSharingType(sharingType.toLowerCase());
        pg.setBedrooms(bedrooms);
        pg.setBathrooms(bathrooms);
        pg.setFloorNumber(floorNumber != null ? floorNumber : 0);
        pg.setPrice(price);
        pg.setSecurityDeposit(securityDeposit != null ? securityDeposit : 0.0);
        pg.setMaintenance(maintenance != null ? maintenance : 0.0);
        pg.setAc(ac != null ? ac : false);
        pg.setFurnished(furnished != null ? furnished : false);
        pg.setOwnerOnFirstFloor(ownerOnFirstFloor != null ? ownerOnFirstFloor : false);
        pg.setFoodAvailable(foodAvailable != null ? foodAvailable : false);
        pg.setPowerBackup(powerBackup != null ? powerBackup : false);
        pg.setParking(parking != null ? parking : false);
        pg.setWaterSupply(waterSupply != null ? waterSupply : "");
        pg.setPreferredTenant(preferredTenant != null ? preferredTenant.toLowerCase() : "");
        pg.setInstructions(instructions);
        pg.setNearbyLandmarks(nearbyLandmarks);
        pg.setCoordinatesLat(coordinatesLat);
        pg.setCoordinatesLng(coordinatesLng);
        pg.setBroker(broker.get());
        pg.setIsActive(true);
        pg.setStatus(PG.PGStatus.available);
        
        if (availabilityDate != null && !availabilityDate.isEmpty()) {
            try {
                pg.setAvailabilityDate(LocalDate.parse(availabilityDate));
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }

        // Upload images
        if (images != null && images.length > 0) {
            List<String> imageUrls = cloudinaryService.uploadImages(images);
            pg.setImages(imageUrls);
        } else {
            pg.setImages(new ArrayList<>());
        }

        // Upload videos
        if (videos != null && videos.length > 0) {
            List<String> videoUrls = cloudinaryService.uploadVideos(videos);
            pg.setVideos(videoUrls);
        } else {
            pg.setVideos(new ArrayList<>());
        }

        PG savedPG = pgRepository.save(pg);
        return convertToResponse(savedPG);
    }

    /**
     * Get all PGs with filters
     */
    public List<PGResponse> getAllPGs(String city, Double minPrice, Double maxPrice,
                                      String sharingType, String ac, String furnished, String search) {
        List<PG> allPGs = pgRepository.findAll();
        
        return allPGs.stream()
                .filter(pg -> {
                    // Only show active PGs with status available or onRent
                    if (!pg.getIsActive() || 
                        (pg.getStatus() != PG.PGStatus.available && pg.getStatus() != PG.PGStatus.onRent)) {
                        return false;
                    }
                    
                    // City filter
                    if (city != null && !city.isEmpty() && !pg.getCity().equalsIgnoreCase(city)) {
                        return false;
                    }
                    
                    // Price range filter
                    if (minPrice != null && pg.getPrice() < minPrice) {
                        return false;
                    }
                    if (maxPrice != null && pg.getPrice() > maxPrice) {
                        return false;
                    }
                    
                    // Sharing type filter
                    if (sharingType != null && !sharingType.isEmpty() && 
                        !pg.getSharingType().equalsIgnoreCase(sharingType)) {
                        return false;
                    }
                    
                    // AC filter
                    if (ac != null && ac.equals("true") && !pg.getAc()) {
                        return false;
                    }
                    
                    // Furnished filter
                    if (furnished != null && furnished.equals("true") && !pg.getFurnished()) {
                        return false;
                    }
                    
                    // Search filter
                    if (search != null && !search.isEmpty()) {
                        String searchLower = search.toLowerCase();
                        if (!pg.getTitle().toLowerCase().contains(searchLower) &&
                            !pg.getLocation().toLowerCase().contains(searchLower)) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get PG by ID
     */
    public PGResponse getPGById(Long id) {
        Optional<PG> pg = pgRepository.findById(id);
        if (pg.isEmpty()) {
            throw new RuntimeException("PG not found");
        }
        return convertToResponse(pg.get());
    }

    /**
     * Get all PGs by broker
     */
    public List<PGResponse> getPGsByBroker(Long brokerId) {
        List<PG> pgs = pgRepository.findByBrokerId(brokerId);
        return pgs.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update PG with file uploads
     */
    public PGResponse updatePG(Long id, String title, String location, String city, String collegeName,
                              String sharingType, Integer bedrooms, Integer bathrooms, Integer floorNumber,
                              Double price, Double securityDeposit, Double maintenance,
                              Double coordinatesLat, Double coordinatesLng,
                              String preferredTenant, String instructions, String nearbyLandmarks,
                              String availabilityDate,
                              Boolean ac, Boolean furnished, Boolean ownerOnFirstFloor,
                              Boolean foodAvailable, Boolean powerBackup, Boolean parking,
                              String waterSupply,
                              MultipartFile[] images, MultipartFile[] videos,
                              String[] existingImages, String[] existingVideos,
                              Long brokerId) throws Exception {
        Optional<PG> pgOptional = pgRepository.findById(id);
        if (pgOptional.isEmpty()) {
            throw new RuntimeException("PG not found");
        }

        PG pg = pgOptional.get();

        // Verify ownership
        if (!pg.getBroker().getId().equals(brokerId)) {
            throw new RuntimeException("Unauthorized: You can only update your own PGs");
        }

        // Update fields
        if (title != null) pg.setTitle(title);
        if (location != null) pg.setLocation(location);
        if (city != null) pg.setCity(city);
        if (collegeName != null) pg.setCollegeName(collegeName);
        if (sharingType != null) pg.setSharingType(sharingType.toLowerCase());
        if (bedrooms != null) pg.setBedrooms(bedrooms);
        if (bathrooms != null) pg.setBathrooms(bathrooms);
        if (floorNumber != null) pg.setFloorNumber(floorNumber);
        if (price != null) pg.setPrice(price);
        if (securityDeposit != null) pg.setSecurityDeposit(securityDeposit);
        if (maintenance != null) pg.setMaintenance(maintenance);
        if (coordinatesLat != null) pg.setCoordinatesLat(coordinatesLat);
        if (coordinatesLng != null) pg.setCoordinatesLng(coordinatesLng);
        if (preferredTenant != null) pg.setPreferredTenant(preferredTenant.toLowerCase());
        if (instructions != null) pg.setInstructions(instructions);
        if (nearbyLandmarks != null) pg.setNearbyLandmarks(nearbyLandmarks);
        if (ac != null) pg.setAc(ac);
        if (furnished != null) pg.setFurnished(furnished);
        if (ownerOnFirstFloor != null) pg.setOwnerOnFirstFloor(ownerOnFirstFloor);
        if (foodAvailable != null) pg.setFoodAvailable(foodAvailable);
        if (powerBackup != null) pg.setPowerBackup(powerBackup);
        if (parking != null) pg.setParking(parking);
        if (waterSupply != null) pg.setWaterSupply(waterSupply);
        
        if (availabilityDate != null && !availabilityDate.isEmpty()) {
            try {
                pg.setAvailabilityDate(LocalDate.parse(availabilityDate));
            } catch (Exception e) {
                // Ignore parsing errors
            }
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
            pg.setImages(imageUrls);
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
            pg.setVideos(videoUrls);
        }

        PG updatedPG = pgRepository.save(pg);
        return convertToResponse(updatedPG);
    }

    /**
     * Update PG status
     */
    public PGResponse updatePGStatus(Long id, String status, Integer rentalPeriod, Long brokerId) {
        Optional<PG> pgOptional = pgRepository.findById(id);
        if (pgOptional.isEmpty()) {
            throw new RuntimeException("PG not found");
        }

        PG pg = pgOptional.get();

        // Verify ownership
        if (!pg.getBroker().getId().equals(brokerId)) {
            throw new RuntimeException("Unauthorized: You can only update your own PGs");
        }

        pg.setStatus(PG.PGStatus.valueOf(status.toLowerCase()));
        
        if (status.equalsIgnoreCase("sold")) {
            pg.setSoldDate(LocalDateTime.now());
            pg.setRentalPeriod(null);
            pg.setRentalStartDate(null);
            pg.setRentalEndDate(null);
        } else if (status.equalsIgnoreCase("onRent") && rentalPeriod != null) {
            pg.setRentalStartDate(LocalDateTime.now());
            pg.setRentalPeriod(rentalPeriod);
            pg.setRentalEndDate(LocalDateTime.now().plusMonths(rentalPeriod));
            pg.setSoldDate(null);
        } else {
            pg.setRentalPeriod(null);
            pg.setRentalStartDate(null);
            pg.setRentalEndDate(null);
            pg.setSoldDate(null);
        }

        PG updatedPG = pgRepository.save(pg);
        return convertToResponse(updatedPG);
    }

    /**
     * Delete PG
     */
    public void deletePG(Long id, Long brokerId) {
        Optional<PG> pgOptional = pgRepository.findById(id);
        if (pgOptional.isEmpty()) {
            throw new RuntimeException("PG not found");
        }

        PG pg = pgOptional.get();

        // Verify ownership
        if (!pg.getBroker().getId().equals(brokerId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own PGs");
        }

        // Soft delete
        pg.setIsActive(false);
        pgRepository.save(pg);
    }

    /**
     * Convert PG entity to response DTO
     */
    private PGResponse convertToResponse(PG pg) {
        Map<String, Double> coordinates = new HashMap<>();
        coordinates.put("lat", pg.getCoordinatesLat());
        coordinates.put("lng", pg.getCoordinatesLng());
        
        return new PGResponse(
                pg.getId(),
                pg.getTitle(),
                pg.getLocation(),
                pg.getCity(),
                pg.getCollegeName(),
                pg.getSharingType(),
                pg.getBedrooms(),
                pg.getBathrooms(),
                pg.getFloorNumber(),
                pg.getPrice(),
                pg.getSecurityDeposit(),
                pg.getMaintenance(),
                pg.getAc(),
                pg.getFurnished(),
                pg.getOwnerOnFirstFloor(),
                pg.getFoodAvailable(),
                pg.getPowerBackup(),
                pg.getParking(),
                pg.getWaterSupply(),
                pg.getPreferredTenant(),
                pg.getAvailabilityDate(),
                pg.getNearbyLandmarks(),
                pg.getInstructions(),
                coordinates,
                pg.getImages() != null ? pg.getImages() : new ArrayList<>(),
                pg.getVideos() != null ? pg.getVideos() : new ArrayList<>(),
                pg.getStatus().name(),
                pg.getRentalPeriod(),
                pg.getSoldDate(),
                pg.getRentalStartDate(),
                pg.getRentalEndDate(),
                pg.getDistanceToCollege(),
                pg.getBroker() != null ? Map.of(
                        "_id", pg.getBroker().getId(),
                        "id", pg.getBroker().getId(),
                        "name", pg.getBroker().getName(),
                        "email", pg.getBroker().getEmail(),
                        "phoneNumber", pg.getBroker().getPhoneNumber() != null ? pg.getBroker().getPhoneNumber() : ""
                ) : null,
                pg.getCreatedAt(),
                pg.getUpdatedAt()
        );
    }
}
