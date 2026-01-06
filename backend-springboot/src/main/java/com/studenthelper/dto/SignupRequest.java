package com.studenthelper.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    private String name;
    private String email;
    private String password;
    private String phoneNumber;
    private String city;
    private String role;
    private String collegeName;
    private Map<String, Object> collegeLocation; // { coordinates: { lat, lng }, address }
}
