package com.studenthelper.service;

import com.studenthelper.dto.ItemResponse;
import com.studenthelper.model.Item;
import com.studenthelper.model.User;
import com.studenthelper.repository.ItemRepository;
import com.studenthelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    /**
     * Get all items with filters - matches Node.js getAllItems
     */
    public List<ItemResponse> getAllItems(String city, String category, Double minPrice, Double maxPrice,
                                         String condition, String status, String search) {
        List<Item> allItems = itemRepository.findAll();
        
        return allItems.stream()
                .filter(item -> {
                    // Status filter (default: available)
                    String itemStatus = status != null && !status.isEmpty() ? status : "available";
                    if (!item.getStatus().name().equalsIgnoreCase(itemStatus)) {
                        return false;
                    }
                    
                    // City filter
                    if (city != null && !city.isEmpty() && !item.getCity().equalsIgnoreCase(city)) {
                        return false;
                    }
                    
                    // Category filter
                    if (category != null && !category.isEmpty() && !item.getCategory().equalsIgnoreCase(category)) {
                        return false;
                    }
                    
                    // Condition filter
                    if (condition != null && !condition.isEmpty() && !item.getCondition().equalsIgnoreCase(condition)) {
                        return false;
                    }
                    
                    // Price range filter
                    if (minPrice != null && item.getPrice() < minPrice) {
                        return false;
                    }
                    if (maxPrice != null && item.getPrice() > maxPrice) {
                        return false;
                    }
                    
                    // Search filter
                    if (search != null && !search.isEmpty()) {
                        String searchLower = search.toLowerCase();
                        if (!item.getTitle().toLowerCase().contains(searchLower) &&
                            !item.getDescription().toLowerCase().contains(searchLower)) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get item by ID
     */
    public ItemResponse getItemById(Long id) {
        Optional<Item> item = itemRepository.findById(id);
        if (item.isEmpty()) {
            throw new RuntimeException("Item not found");
        }
        return convertToResponse(item.get());
    }

    /**
     * Get items by seller
     */
    public List<ItemResponse> getItemsBySeller(Long sellerId) {
        List<Item> items = itemRepository.findBySellerId(sellerId);
        return items.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Create item with file uploads
     */
    public ItemResponse createItem(String title, String description, String category, String subcategory,
                                   Double price, Boolean negotiable, String condition, String city, String location,
                                   String brand, String model, Integer year, String contactMethod,
                                   MultipartFile[] images, Long sellerId) throws Exception {
        Optional<User> seller = userRepository.findById(sellerId);
        if (seller.isEmpty()) {
            throw new RuntimeException("Seller not found");
        }

        Item item = new Item();
        item.setTitle(title);
        item.setDescription(description);
        item.setCategory(category);
        item.setSubcategory(subcategory);
        item.setPrice(price);
        item.setNegotiable(negotiable != null ? negotiable : false);
        item.setCondition(condition);
        item.setCity(city);
        item.setLocation(location);
        item.setBrand(brand);
        item.setModel(model);
        item.setYear(year);
        item.setContactMethod(contactMethod != null ? contactMethod : "chat");
        item.setSeller(seller.get());
        item.setStatus(Item.ItemStatus.available);

        // Upload images
        if (images != null && images.length > 0) {
            List<String> imageUrls = cloudinaryService.uploadImages(images);
            item.setImages(imageUrls);
        } else {
            item.setImages(new ArrayList<>());
        }

        Item savedItem = itemRepository.save(item);
        return convertToResponse(savedItem);
    }

    /**
     * Update item with file uploads
     */
    public ItemResponse updateItem(Long id, String title, String description, String category, String subcategory,
                                   Double price, Boolean negotiable, String condition, String city, String location,
                                   String brand, String model, Integer year, String contactMethod,
                                   MultipartFile[] images, String[] existingImages, Long sellerId) throws Exception {
        Optional<Item> itemOptional = itemRepository.findById(id);
        if (itemOptional.isEmpty()) {
            throw new RuntimeException("Item not found");
        }

        Item item = itemOptional.get();

        // Verify ownership
        if (!item.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("Unauthorized: You can only update your own items");
        }

        // Update fields
        if (title != null) item.setTitle(title);
        if (description != null) item.setDescription(description);
        if (category != null) item.setCategory(category);
        if (subcategory != null) item.setSubcategory(subcategory);
        if (price != null) item.setPrice(price);
        if (negotiable != null) item.setNegotiable(negotiable);
        if (condition != null) item.setCondition(condition);
        if (city != null) item.setCity(city);
        if (location != null) item.setLocation(location);
        if (brand != null) item.setBrand(brand);
        if (model != null) item.setModel(model);
        if (year != null) item.setYear(year);
        if (contactMethod != null) item.setContactMethod(contactMethod);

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
            item.setImages(imageUrls);
        }

        Item updatedItem = itemRepository.save(item);
        return convertToResponse(updatedItem);
    }

    /**
     * Update item status
     */
    public ItemResponse updateItemStatus(Long id, String status, Long sellerId) {
        Optional<Item> itemOptional = itemRepository.findById(id);
        if (itemOptional.isEmpty()) {
            throw new RuntimeException("Item not found");
        }

        Item item = itemOptional.get();

        // Verify ownership
        if (!item.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("Unauthorized: You can only update your own items");
        }

        item.setStatus(Item.ItemStatus.valueOf(status.toLowerCase()));
        Item updatedItem = itemRepository.save(item);
        return convertToResponse(updatedItem);
    }

    /**
     * Delete item
     */
    public void deleteItem(Long id, Long sellerId) {
        Optional<Item> itemOptional = itemRepository.findById(id);
        if (itemOptional.isEmpty()) {
            throw new RuntimeException("Item not found");
        }

        Item item = itemOptional.get();

        // Verify ownership
        if (!item.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own items");
        }

        itemRepository.deleteById(id);
    }

    /**
     * Convert item entity to response DTO
     */
    private ItemResponse convertToResponse(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getCategory(),
                item.getSubcategory(),
                item.getPrice(),
                item.getNegotiable(),
                item.getCondition(),
                item.getCity(),
                item.getLocation(),
                item.getImages() != null ? item.getImages() : new ArrayList<>(),
                item.getStatus().name(),
                item.getBrand(),
                item.getModel(),
                item.getYear(),
                item.getContactMethod(),
                item.getSeller() != null ? Map.of(
                        "_id", item.getSeller().getId(),
                        "id", item.getSeller().getId(),
                        "name", item.getSeller().getName(),
                        "email", item.getSeller().getEmail(),
                        "phoneNumber", item.getSeller().getPhoneNumber() != null ? item.getSeller().getPhoneNumber() : "",
                        "city", item.getSeller().getCity() != null ? item.getSeller().getCity() : ""
                ) : null,
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
