package com.studenthelper.controller;

import com.studenthelper.dto.ApiResponse;
import com.studenthelper.dto.HostelRequest;
import com.studenthelper.dto.HostelResponse;
import com.studenthelper.service.HostelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hostel")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, maxAge = 3600)
public class HostelController {

    @Autowired
    private HostelService hostelService;

    /**
     * Get all hostels (public) - matches Node.js getAllHostels
     */
    @GetMapping
    public ResponseEntity<?> getAllHostels(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Double minFees,
            @RequestParam(required = false) Double maxFees,
            @RequestParam(required = false) String facilities,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        try {
            List<HostelResponse> hostels = hostelService.getAllHostels(city, gender, minFees, maxFees, facilities, status, search);
            return ResponseEntity.ok(ApiResponse.success("Hostels fetched successfully", Map.of("count", hostels.size(), "hostels", hostels)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching hostels: " + e.getMessage()));
        }
    }

    /**
     * Get hostel by ID (public)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getHostelById(@PathVariable Long id) {
        try {
            HostelResponse hostel = hostelService.getHostelById(id);
            return ResponseEntity.ok(ApiResponse.success("Hostel fetched successfully", Map.of("hostel", hostel)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching hostel: " + e.getMessage()));
        }
    }

    /**
     * Get my hostels (authenticated - hostelAdmin only) - matches Node.js getMyHostels
     */
    @GetMapping("/my-hostels")
    public ResponseEntity<?> getMyHostels(HttpServletRequest request) {
        try {
            Long adminId = (Long) request.getAttribute("userId");
            if (adminId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            List<HostelResponse> hostels = hostelService.getHostelsByAdmin(adminId);
            return ResponseEntity.ok(ApiResponse.success("Hostels fetched successfully", Map.of("count", hostels.size(), "hostels", hostels)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching hostels: " + e.getMessage()));
        }
    }

    /**
     * Create a new hostel (authenticated - hostelAdmin only) - with file upload
     */
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> createHostel(
            @RequestPart("name") String name,
            @RequestPart("location") String location,
            @RequestPart("city") String city,
            @RequestPart(required = false) String address,
            @RequestPart("gender") String gender,
            @RequestPart("totalRooms") String totalRooms,
            @RequestPart("availableRooms") String availableRooms,
            @RequestPart("fees") String fees,
            @RequestPart(required = false) String feesPeriod,
            @RequestPart("coordinates[lat]") String coordinatesLat,
            @RequestPart("coordinates[lng]") String coordinatesLng,
            @RequestPart(required = false) String description,
            @RequestPart(required = false) String rules,
            @RequestPart(required = false) String contactNumber,
            @RequestPart(required = false) String contactEmail,
            @RequestPart(required = false) MultipartFile[] images,
            @RequestPart(required = false) MultipartFile[] videos,
            @RequestPart(required = false) String facilitiesMess,
            @RequestPart(required = false) String facilitiesWifi,
            @RequestPart(required = false) String facilitiesLaundry,
            @RequestPart(required = false) String facilitiesGym,
            HttpServletRequest request) {
        try {
            Long adminId = (Long) request.getAttribute("userId");
            if (adminId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            HostelResponse response = hostelService.createHostel(
                    name, location, city, address, gender,
                    Integer.parseInt(totalRooms), Integer.parseInt(availableRooms),
                    Double.parseDouble(fees), feesPeriod != null ? feesPeriod : "monthly",
                    Double.parseDouble(coordinatesLat), Double.parseDouble(coordinatesLng),
                    description, rules, contactNumber, contactEmail,
                    images, videos,
                    "true".equals(facilitiesMess), "true".equals(facilitiesWifi),
                    "true".equals(facilitiesLaundry), "true".equals(facilitiesGym),
                    adminId);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Hostel created successfully", Map.of("hostel", response)));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error creating hostel: " + e.getMessage()));
        }
    }

    /**
     * Update hostel (authenticated - hostelAdmin only) - with file upload
     */
    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<?> updateHostel(
            @PathVariable Long id,
            @RequestPart(required = false) String name,
            @RequestPart(required = false) String location,
            @RequestPart(required = false) String city,
            @RequestPart(required = false) String address,
            @RequestPart(required = false) String gender,
            @RequestPart(required = false) String totalRooms,
            @RequestPart(required = false) String availableRooms,
            @RequestPart(required = false) String fees,
            @RequestPart(required = false) String feesPeriod,
            @RequestPart(required = false) String coordinatesLat,
            @RequestPart(required = false) String coordinatesLng,
            @RequestPart(required = false) String description,
            @RequestPart(required = false) String rules,
            @RequestPart(required = false) String contactNumber,
            @RequestPart(required = false) String contactEmail,
            @RequestPart(required = false) MultipartFile[] images,
            @RequestPart(required = false) MultipartFile[] videos,
            @RequestPart(required = false) String[] existingImages,
            @RequestPart(required = false) String[] existingVideos,
            @RequestPart(required = false) String facilitiesMess,
            @RequestPart(required = false) String facilitiesWifi,
            @RequestPart(required = false) String facilitiesLaundry,
            @RequestPart(required = false) String facilitiesGym,
            HttpServletRequest request) {
        try {
            Long adminId = (Long) request.getAttribute("userId");
            if (adminId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            HostelResponse response = hostelService.updateHostel(
                    id, name, location, city, address, gender,
                    totalRooms != null ? Integer.parseInt(totalRooms) : null,
                    availableRooms != null ? Integer.parseInt(availableRooms) : null,
                    fees != null ? Double.parseDouble(fees) : null,
                    feesPeriod,
                    coordinatesLat != null ? Double.parseDouble(coordinatesLat) : null,
                    coordinatesLng != null ? Double.parseDouble(coordinatesLng) : null,
                    description, rules, contactNumber, contactEmail,
                    images, videos, existingImages, existingVideos,
                    facilitiesMess != null ? "true".equals(facilitiesMess) : null,
                    facilitiesWifi != null ? "true".equals(facilitiesWifi) : null,
                    facilitiesLaundry != null ? "true".equals(facilitiesLaundry) : null,
                    facilitiesGym != null ? "true".equals(facilitiesGym) : null,
                    adminId);
            
            return ResponseEntity.ok(ApiResponse.success("Hostel updated successfully", Map.of("hostel", response)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating hostel: " + e.getMessage()));
        }
    }

    /**
     * Update hostel status (authenticated - hostelAdmin only)
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateHostelStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody,
            HttpServletRequest request) {
        try {
            Long adminId = (Long) request.getAttribute("userId");
            if (adminId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            String status = requestBody.get("status");
            HostelResponse response = hostelService.updateHostelStatus(id, status, adminId);
            return ResponseEntity.ok(ApiResponse.success("Hostel status updated successfully", Map.of("hostel", response)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating hostel status: " + e.getMessage()));
        }
    }

    /**
     * Delete hostel (authenticated - hostelAdmin only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteHostel(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long adminId = (Long) request.getAttribute("userId");
            if (adminId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            hostelService.deleteHostel(id, adminId);
            return ResponseEntity.ok(ApiResponse.success("Hostel deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error deleting hostel: " + e.getMessage()));
        }
    }
}
