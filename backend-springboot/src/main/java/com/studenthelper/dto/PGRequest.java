package com.studenthelper.dto;

import java.util.List;

public class PGRequest {
    private String name;
    private String city;
    private String address;
    private Double latitude;
    private Double longitude;
    private String description;
    private Double rent;
    private Double depositAmount;
    private Boolean isFurnished;
    private Boolean hasAc;
    private Boolean hasWifi;
    private Boolean hasParking;
    private Boolean hasMess;
    private Boolean ownerOnFirstFloor;
    private String rules;
    private String specialInstructions;
    private List<String> imageUrls;

    public PGRequest() {}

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

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getRent() { return rent; }
    public void setRent(Double rent) { this.rent = rent; }

    public Double getDepositAmount() { return depositAmount; }
    public void setDepositAmount(Double depositAmount) { this.depositAmount = depositAmount; }

    public Boolean getIsFurnished() { return isFurnished; }
    public void setIsFurnished(Boolean isFurnished) { this.isFurnished = isFurnished; }

    public Boolean getHasAc() { return hasAc; }
    public void setHasAc(Boolean hasAc) { this.hasAc = hasAc; }

    public Boolean getHasWifi() { return hasWifi; }
    public void setHasWifi(Boolean hasWifi) { this.hasWifi = hasWifi; }

    public Boolean getHasParking() { return hasParking; }
    public void setHasParking(Boolean hasParking) { this.hasParking = hasParking; }

    public Boolean getHasMess() { return hasMess; }
    public void setHasMess(Boolean hasMess) { this.hasMess = hasMess; }

    public Boolean getOwnerOnFirstFloor() { return ownerOnFirstFloor; }
    public void setOwnerOnFirstFloor(Boolean ownerOnFirstFloor) { this.ownerOnFirstFloor = ownerOnFirstFloor; }

    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }
}
