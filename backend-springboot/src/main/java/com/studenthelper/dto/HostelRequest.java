package com.studenthelper.dto;

import java.util.List;

public class HostelRequest {
    private String name;
    private String city;
    private String address;
    private Double latitude;
    private Double longitude;
    private String gender; // BOYS, GIRLS, MIXED
    private String description;
    private Boolean hasMess;
    private Boolean hasWifi;
    private Boolean hasLaundry;
    private Boolean hasGym;
    private Boolean hasAc;
    private String rules;
    private String facilities;
    private List<String> imageUrls;

    public HostelRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getHasMess() { return hasMess; }
    public void setHasMess(Boolean hasMess) { this.hasMess = hasMess; }

    public Boolean getHasWifi() { return hasWifi; }
    public void setHasWifi(Boolean hasWifi) { this.hasWifi = hasWifi; }

    public Boolean getHasLaundry() { return hasLaundry; }
    public void setHasLaundry(Boolean hasLaundry) { this.hasLaundry = hasLaundry; }

    public Boolean getHasGym() { return hasGym; }
    public void setHasGym(Boolean hasGym) { this.hasGym = hasGym; }

    public Boolean getHasAc() { return hasAc; }
    public void setHasAc(Boolean hasAc) { this.hasAc = hasAc; }

    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }

    public String getFacilities() { return facilities; }
    public void setFacilities(String facilities) { this.facilities = facilities; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }
}
