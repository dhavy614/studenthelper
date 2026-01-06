package com.studenthelper.controller;

import com.studenthelper.dto.ApiResponse;
import com.studenthelper.dto.ItemRequest;
import com.studenthelper.dto.ItemResponse;
import com.studenthelper.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/item")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, maxAge = 3600)
public class ItemController {

    @Autowired
    private ItemService itemService;

    /**
     * Get all items (public) - matches Node.js getAllItems
     */
    @GetMapping
    public ResponseEntity<?> getAllItems(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        try {
            List<ItemResponse> items = itemService.getAllItems(city, category, minPrice, maxPrice, condition, status, search);
            return ResponseEntity.ok(ApiResponse.success("Items fetched successfully", Map.of("count", items.size(), "items", items)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching items: " + e.getMessage()));
        }
    }

    /**
     * Get item by ID (public)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getItemById(@PathVariable Long id) {
        try {
            ItemResponse item = itemService.getItemById(id);
            return ResponseEntity.ok(ApiResponse.success("Item fetched successfully", Map.of("item", item)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching item: " + e.getMessage()));
        }
    }

    /**
     * Get my items (authenticated - student only) - matches Node.js getMyItems
     */
    @GetMapping("/my-items")
    public ResponseEntity<?> getMyItems(HttpServletRequest request) {
        try {
            Long sellerId = (Long) request.getAttribute("userId");
            if (sellerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            List<ItemResponse> items = itemService.getItemsBySeller(sellerId);
            return ResponseEntity.ok(ApiResponse.success("Items fetched successfully", Map.of("count", items.size(), "items", items)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error fetching items: " + e.getMessage()));
        }
    }

    /**
     * Create a new item (authenticated - student only) - with file upload
     */
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> createItem(
            @RequestPart("title") String title,
            @RequestPart("description") String description,
            @RequestPart("category") String category,
            @RequestPart(required = false) String subcategory,
            @RequestPart("price") String price,
            @RequestPart(required = false) String negotiable,
            @RequestPart("condition") String condition,
            @RequestPart("city") String city,
            @RequestPart(required = false) String location,
            @RequestPart(required = false) String brand,
            @RequestPart(required = false) String model,
            @RequestPart(required = false) String year,
            @RequestPart(required = false) String contactMethod,
            @RequestPart("images") MultipartFile[] images,
            HttpServletRequest request) {
        try {
            Long sellerId = (Long) request.getAttribute("userId");
            if (sellerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            ItemResponse response = itemService.createItem(
                    title, description, category, subcategory,
                    Double.parseDouble(price), "true".equals(negotiable),
                    condition, city, location, brand, model,
                    year != null ? Integer.parseInt(year) : null,
                    contactMethod != null ? contactMethod : "chat",
                    images, sellerId);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Item created successfully", Map.of("item", response)));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error creating item: " + e.getMessage()));
        }
    }

    /**
     * Update item (authenticated - student only) - with file upload
     */
    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<?> updateItem(
            @PathVariable Long id,
            @RequestPart(required = false) String title,
            @RequestPart(required = false) String description,
            @RequestPart(required = false) String category,
            @RequestPart(required = false) String subcategory,
            @RequestPart(required = false) String price,
            @RequestPart(required = false) String negotiable,
            @RequestPart(required = false) String condition,
            @RequestPart(required = false) String city,
            @RequestPart(required = false) String location,
            @RequestPart(required = false) String brand,
            @RequestPart(required = false) String model,
            @RequestPart(required = false) String year,
            @RequestPart(required = false) String contactMethod,
            @RequestPart(required = false) MultipartFile[] images,
            @RequestPart(required = false) String[] existingImages,
            HttpServletRequest request) {
        try {
            Long sellerId = (Long) request.getAttribute("userId");
            if (sellerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            ItemResponse response = itemService.updateItem(
                    id, title, description, category, subcategory,
                    price != null ? Double.parseDouble(price) : null,
                    negotiable != null ? "true".equals(negotiable) : null,
                    condition, city, location, brand, model,
                    year != null ? Integer.parseInt(year) : null,
                    contactMethod, images, existingImages, sellerId);
            
            return ResponseEntity.ok(ApiResponse.success("Item updated successfully", Map.of("item", response)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating item: " + e.getMessage()));
        }
    }

    /**
     * Update item status (authenticated - student only)
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateItemStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody,
            HttpServletRequest request) {
        try {
            Long sellerId = (Long) request.getAttribute("userId");
            if (sellerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            
            String status = requestBody.get("status");
            ItemResponse response = itemService.updateItemStatus(id, status, sellerId);
            return ResponseEntity.ok(ApiResponse.success("Item status updated to " + status, Map.of("item", response)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating item status: " + e.getMessage()));
        }
    }

    /**
     * Delete item (authenticated - student only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long sellerId = (Long) request.getAttribute("userId");
            if (sellerId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("User not authenticated"));
            }
            itemService.deleteItem(id, sellerId);
            return ResponseEntity.ok(ApiResponse.success("Item deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error deleting item: " + e.getMessage()));
        }
    }
}
