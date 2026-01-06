package com.studenthelper.controller;

import com.studenthelper.dto.ApiResponse;
import com.studenthelper.dto.LoginRequest;
import com.studenthelper.dto.SignupRequest;
import com.studenthelper.model.User;
import com.studenthelper.security.JwtTokenProvider;
import com.studenthelper.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AuthController {
    
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        try {
            // Validation
            if (signupRequest.getName() == null || signupRequest.getEmail() == null || 
                signupRequest.getPassword() == null || signupRequest.getPhoneNumber() == null ||
                signupRequest.getCity() == null || signupRequest.getRole() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Please provide all required fields"));
            }
            
            // Check if email already exists
            if (userService.emailExists(signupRequest.getEmail())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("User with this email already exists"));
            }
            
            // Normalize role
            String role = signupRequest.getRole().replaceAll("\\s+", "").toLowerCase();
            if (role.equals("hosteladmin")) {
                role = "hostelAdmin";
            }
            
            // Validate role
            if (!role.equals("student") && !role.equals("broker") && !role.equals("hostelAdmin")) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Role must be student, broker, or hostelAdmin"));
            }
            
            // Validate student has college name
            if (role.equals("student") && (signupRequest.getCollegeName() == null || signupRequest.getCollegeName().trim().isEmpty())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("College name is required for students"));
            }
            
            // Clean phone number
            String cleanPhoneNumber = signupRequest.getPhoneNumber().replaceAll("\\D", "");
            if (cleanPhoneNumber.length() != 10) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Phone number must be exactly 10 digits"));
            }
            
            // Create new user
            User user = new User();
            user.setName(signupRequest.getName().trim());
            user.setEmail(signupRequest.getEmail().toLowerCase().trim());
            user.setPassword(signupRequest.getPassword());
            user.setPhoneNumber(cleanPhoneNumber);
            user.setCity(signupRequest.getCity().trim());
            user.setRole(User.UserRole.valueOf(role));
            
            // Set college name and location for students
            if (role.equals("student") && signupRequest.getCollegeName() != null) {
                user.setCollegeName(signupRequest.getCollegeName().trim());
                
                if (signupRequest.getCollegeLocation() != null) {
                    Map<String, Object> coordinates = (Map<String, Object>) signupRequest.getCollegeLocation().get("coordinates");
                    if (coordinates != null) {
                        user.setCollegeLocationLat(((Number) coordinates.get("lat")).doubleValue());
                        user.setCollegeLocationLng(((Number) coordinates.get("lng")).doubleValue());
                    }
                    if (signupRequest.getCollegeLocation().get("address") != null) {
                        user.setCollegeLocationAddress(signupRequest.getCollegeLocation().get("address").toString());
                    }
                }
            }
            
            User savedUser = userService.createUser(user);
            
            // Generate JWT token
            String token = tokenProvider.generateToken(savedUser.getEmail(), savedUser.getId());
            
            // Build user response
            Map<String, Object> userResponse = new HashMap<>();
            userResponse.put("id", savedUser.getId());
            userResponse.put("name", savedUser.getName());
            userResponse.put("email", savedUser.getEmail());
            userResponse.put("role", savedUser.getRole().name());
            userResponse.put("city", savedUser.getCity());
            userResponse.put("phoneNumber", savedUser.getPhoneNumber());
            if (savedUser.getCollegeName() != null) {
                userResponse.put("collegeName", savedUser.getCollegeName());
            }
            if (savedUser.getCollegeLocationLat() != null && savedUser.getCollegeLocationLng() != null) {
                Map<String, Object> collegeLocation = new HashMap<>();
                Map<String, Double> coordinates = new HashMap<>();
                coordinates.put("lat", savedUser.getCollegeLocationLat());
                coordinates.put("lng", savedUser.getCollegeLocationLng());
                collegeLocation.put("coordinates", coordinates);
                if (savedUser.getCollegeLocationAddress() != null) {
                    collegeLocation.put("address", savedUser.getCollegeLocationAddress());
                }
                userResponse.put("collegeLocation", collegeLocation);
            }
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.authSuccess(token, userResponse, "User created successfully"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid role: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error registering user: " + e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Validation
            if (loginRequest.getEmail() == null || loginRequest.getPassword() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Please provide email and password"));
            }
            
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            
            User user = userService.getUserByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            String token = tokenProvider.generateToken(user.getEmail(), user.getId());
            
            // Build user response matching Node.js format
            Map<String, Object> userResponse = new HashMap<>();
            userResponse.put("id", user.getId());
            userResponse.put("name", user.getName());
            userResponse.put("email", user.getEmail());
            userResponse.put("role", user.getRole().name());
            userResponse.put("city", user.getCity());
            userResponse.put("phoneNumber", user.getPhoneNumber());
            if (user.getCollegeName() != null) {
                userResponse.put("collegeName", user.getCollegeName());
            }
            if (user.getCollegeLocationLat() != null && user.getCollegeLocationLng() != null) {
                Map<String, Object> collegeLocation = new HashMap<>();
                Map<String, Double> coordinates = new HashMap<>();
                coordinates.put("lat", user.getCollegeLocationLat());
                coordinates.put("lng", user.getCollegeLocationLng());
                collegeLocation.put("coordinates", coordinates);
                if (user.getCollegeLocationAddress() != null) {
                    collegeLocation.put("address", user.getCollegeLocationAddress());
                }
                userResponse.put("collegeLocation", collegeLocation);
            }
            
            return ResponseEntity.ok(ApiResponse.authSuccess(token, userResponse, "Login successful"));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid email or password"));
        }
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Authentication required"));
            }
            
            String token = authHeader.substring(7);
            Long userId = tokenProvider.getUserIdFromToken(token);
            
            User user = userService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Build user response
            Map<String, Object> userResponse = new HashMap<>();
            userResponse.put("id", user.getId());
            userResponse.put("name", user.getName());
            userResponse.put("email", user.getEmail());
            userResponse.put("role", user.getRole().name());
            userResponse.put("city", user.getCity());
            userResponse.put("phoneNumber", user.getPhoneNumber());
            if (user.getCollegeName() != null) {
                userResponse.put("collegeName", user.getCollegeName());
            }
            if (user.getCollegeLocationLat() != null && user.getCollegeLocationLng() != null) {
                Map<String, Object> collegeLocation = new HashMap<>();
                Map<String, Double> coordinates = new HashMap<>();
                coordinates.put("lat", user.getCollegeLocationLat());
                coordinates.put("lng", user.getCollegeLocationLng());
                collegeLocation.put("coordinates", coordinates);
                if (user.getCollegeLocationAddress() != null) {
                    collegeLocation.put("address", user.getCollegeLocationAddress());
                }
                userResponse.put("collegeLocation", collegeLocation);
            }
            
            return ResponseEntity.ok(ApiResponse.success(userResponse));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Error: " + e.getMessage()));
        }
    }
}
