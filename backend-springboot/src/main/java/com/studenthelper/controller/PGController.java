package com.studenthelper.controller;

import com.studenthelper.dto.ApiResponse;
import com.studenthelper.dto.PGResponse;
import com.studenthelper.service.PGService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pg")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, maxAge = 3600)
public class PGController {

    @Autowired
    private PGService pgService;

    /**
     * Create a new PG listing (authenticated - broker only) - with file upload
     */
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> createPG(
            @RequestPart("title") String title,
            @RequestPart("location") String location,
            @RequestPart("city") String city,
            @RequestPart("collegeName") String collegeName,
            @RequestPart("sharingType") String sharingType,
            @RequestPart("bedrooms") String bedrooms,
            @RequestPart("bathrooms") String bathrooms,
            @RequestPart(required = false) String floorNumber,
            @RequestPart("price") String price,
            @RequestPart(required = false) String securityDeposit,
            @RequestPart(required = false) String maintenance,
            @RequestPart("coordinates[lat]") String coordinatesLat,
            @RequestPart("coordinates[lng]") String coordinatesLng,
            @RequestPart(required = false) String preferredTenant,
            @RequestPart(required = false) String instructions,
            @RequestPart(required = false) String nearbyLandmarks,
            @RequestPart(required = false) String availabilityDate,
            @RequestPart(required = false) String ac,
            @RequestPart(required = false) String furnished,
            @RequestPart(required = false) String ownerOnFirstFloor,
            @RequestPart(required = false) String foodAvailable,
            @RequestPart(required = false) String powerBackup,
            @RequestPart(required = false) String parking,
            @RequestPart(required = false) String waterSupply,
            @RequestPart(required = false) MultipartFile[] images,
            @RequestPart(required = false) MultipartFile[] videos,
            HttpServletRequest request) {
        try {
            Long brokerId = (Long) request.getAttribute("userId");
            if (brokerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated. Please login again."));
            }
            
            PGResponse response = pgService.createPG(
                    title, location, city, collegeName,
                    sharingType, Integer.parseInt(bedrooms), Integer.parseInt(bathrooms),
                    floorNumber != null ? Integer.parseInt(floorNumber) : 0,
                    Double.parseDouble(price),
                    securityDeposit != null ? Double.parseDouble(securityDeposit) : 0.0,
                    maintenance != null ? Double.parseDouble(maintenance) : 0.0,
                    Double.parseDouble(coordinatesLat), Double.parseDouble(coordinatesLng),
                    preferredTenant != null ? preferredTenant : "",
                    instructions, nearbyLandmarks, availabilityDate,
                    "true".equals(ac), "true".equals(furnished),
                    "true".equals(ownerOnFirstFloor), "true".equals(foodAvailable),
                    "true".equals(powerBackup), "true".equals(parking),
                    waterSupply != null ? waterSupply : "",
                    images, videos, brokerId);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("PG created successfully", Map.of("pg", response)));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error creating PG: " + e.getMessage()));
        }
    }

    /**
     * Get all active PGs (public)
     */
    @GetMapping
    public ResponseEntity<?> getAllPGs(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String sharingType,
            @RequestParam(required = false) String ac,
            @RequestParam(required = false) String furnished,
            @RequestParam(required = false) String search) {
        try {
            List<PGResponse> pgs = pgService.getAllPGs(city, minPrice, maxPrice, sharingType, ac, furnished, search);
            return ResponseEntity.ok(ApiResponse.success("PGs fetched successfully", Map.of("count", pgs.size(), "pgs", pgs)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching PGs: " + e.getMessage()));
        }
    }

    /**
     * Get PG by ID (public)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPGById(@PathVariable Long id) {
        try {
            PGResponse pg = pgService.getPGById(id);
            return ResponseEntity.ok(ApiResponse.success("PG fetched successfully", Map.of("pg", pg)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching PG: " + e.getMessage()));
        }
    }

    /**
     * Get all PGs of authenticated broker (authenticated - broker only)
     */
    @GetMapping("/my-pgs")
    public ResponseEntity<?> getMyPGs(HttpServletRequest request) {
        try {
            Long brokerId = (Long) request.getAttribute("userId");
            if (brokerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            List<PGResponse> pgs = pgService.getPGsByBroker(brokerId);
            return ResponseEntity.ok(ApiResponse.success("PGs fetched successfully", Map.of("count", pgs.size(), "pgs", pgs)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching PGs: " + e.getMessage()));
        }
    }

    /**
     * Update PG details (authenticated - broker only) - with file upload
     */
    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<?> updatePG(
            @PathVariable Long id,
            @RequestPart(required = false) String title,
            @RequestPart(required = false) String location,
            @RequestPart(required = false) String city,
            @RequestPart(required = false) String collegeName,
            @RequestPart(required = false) String sharingType,
            @RequestPart(required = false) String bedrooms,
            @RequestPart(required = false) String bathrooms,
            @RequestPart(required = false) String floorNumber,
            @RequestPart(required = false) String price,
            @RequestPart(required = false) String securityDeposit,
            @RequestPart(required = false) String maintenance,
            @RequestPart(required = false) String coordinatesLat,
            @RequestPart(required = false) String coordinatesLng,
            @RequestPart(required = false) String preferredTenant,
            @RequestPart(required = false) String instructions,
            @RequestPart(required = false) String nearbyLandmarks,
            @RequestPart(required = false) String availabilityDate,
            @RequestPart(required = false) String ac,
            @RequestPart(required = false) String furnished,
            @RequestPart(required = false) String ownerOnFirstFloor,
            @RequestPart(required = false) String foodAvailable,
            @RequestPart(required = false) String powerBackup,
            @RequestPart(required = false) String parking,
            @RequestPart(required = false) String waterSupply,
            @RequestPart(required = false) MultipartFile[] images,
            @RequestPart(required = false) MultipartFile[] videos,
            @RequestPart(required = false) String[] existingImages,
            @RequestPart(required = false) String[] existingVideos,
            HttpServletRequest request) {
        try {
            Long brokerId = (Long) request.getAttribute("userId");
            if (brokerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            PGResponse response = pgService.updatePG(
                    id, title, location, city, collegeName,
                    sharingType, bedrooms != null ? Integer.parseInt(bedrooms) : null,
                    bathrooms != null ? Integer.parseInt(bathrooms) : null,
                    floorNumber != null ? Integer.parseInt(floorNumber) : null,
                    price != null ? Double.parseDouble(price) : null,
                    securityDeposit != null ? Double.parseDouble(securityDeposit) : null,
                    maintenance != null ? Double.parseDouble(maintenance) : null,
                    coordinatesLat != null ? Double.parseDouble(coordinatesLat) : null,
                    coordinatesLng != null ? Double.parseDouble(coordinatesLng) : null,
                    preferredTenant, instructions, nearbyLandmarks, availabilityDate,
                    ac != null ? "true".equals(ac) : null,
                    furnished != null ? "true".equals(furnished) : null,
                    ownerOnFirstFloor != null ? "true".equals(ownerOnFirstFloor) : null,
                    foodAvailable != null ? "true".equals(foodAvailable) : null,
                    powerBackup != null ? "true".equals(powerBackup) : null,
                    parking != null ? "true".equals(parking) : null,
                    waterSupply, images, videos, existingImages, existingVideos, brokerId);
            
            return ResponseEntity.ok(ApiResponse.success("PG updated successfully", Map.of("pg", response)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating PG: " + e.getMessage()));
        }
    }

    /**
     * Update PG status (authenticated - broker only)
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updatePGStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {
        try {
            Long brokerId = (Long) request.getAttribute("userId");
            if (brokerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            String status = (String) requestBody.get("status");
            Integer rentalPeriod = requestBody.get("rentalPeriod") != null ? 
                    Integer.parseInt(requestBody.get("rentalPeriod").toString()) : null;
            
            PGResponse response = pgService.updatePGStatus(id, status, rentalPeriod, brokerId);
            return ResponseEntity.ok(ApiResponse.success("PG status updated successfully", Map.of("pg", response)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating PG status: " + e.getMessage()));
        }
    }

    /**
     * Delete PG listing (authenticated - broker only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePG(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long brokerId = (Long) request.getAttribute("userId");
            if (brokerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            pgService.deletePG(id, brokerId);
            return ResponseEntity.ok(ApiResponse.success("PG deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error deleting PG: " + e.getMessage()));
        }
    }
}
