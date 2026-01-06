package com.studenthelper.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(
            @Value("${cloudinary.cloud_name}") String cloudName,
            @Value("${cloudinary.api_key}") String apiKey,
            @Value("${cloudinary.api_secret}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret
        ));
    }

    /**
     * Upload a single image to Cloudinary
     */
    public String uploadImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }

        Map<?, ?> uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("resource_type", "image")
        );

        return (String) uploadResult.get("secure_url");
    }

    /**
     * Upload multiple images to Cloudinary
     */
    public List<String> uploadImages(MultipartFile[] files) throws IOException {
        List<String> imageUrls = new ArrayList<>();
        
        if (files == null || files.length == 0) {
            return imageUrls;
        }

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                try {
                    String url = uploadImage(file);
                    imageUrls.add(url);
                } catch (Exception e) {
                    System.err.println("Error uploading image: " + file.getOriginalFilename() + " - " + e.getMessage());
                    // Continue with other files
                }
            }
        }

        return imageUrls;
    }

    /**
     * Upload a single video to Cloudinary
     */
    public String uploadVideo(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }

        Map<?, ?> uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("resource_type", "video")
        );

        return (String) uploadResult.get("secure_url");
    }

    /**
     * Upload multiple videos to Cloudinary
     */
    public List<String> uploadVideos(MultipartFile[] files) throws IOException {
        List<String> videoUrls = new ArrayList<>();
        
        if (files == null || files.length == 0) {
            return videoUrls;
        }

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                try {
                    String url = uploadVideo(file);
                    videoUrls.add(url);
                } catch (Exception e) {
                    System.err.println("Error uploading video: " + file.getOriginalFilename() + " - " + e.getMessage());
                    // Continue with other files
                }
            }
        }

        return videoUrls;
    }
}

