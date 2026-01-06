# Spring Boot Migration - Complete Fix Guide

## Overview
This document outlines all changes needed to make Spring Boot backend work exactly like MERN backend.

## Critical Issues to Fix

### 1. Route Mappings Must Match Node.js Backend

**Node.js Routes:**
- `/api/auth/*` ✅ (already correct)
- `/api/pg/*` ❌ (Spring Boot uses `/api/pgs`)
- `/api/hostel/*` ❌ (Spring Boot uses `/api/hostels`)
- `/api/item/*` ❌ (Spring Boot uses `/api/items`)
- `/api/message/*` ❌ (Spring Boot uses `/api/messages`)
- `/api/user/*` ❌ (check if exists)
- `/api/distance/*` ❌ (check if exists)

**Fix:** Update all `@RequestMapping` annotations in controllers to match Node.js routes.

### 2. Response Format Must Match

**Node.js Response Format:**
```json
{
  "success": true,
  "message": "...",
  "data": {...}
}
```

**Current Spring Boot:** Returns different format
**Fix:** Create a standard `ApiResponse<T>` wrapper class

### 3. User Model Missing Fields

**Missing:**
- `name` (has `fullName` instead)
- `collegeLocation` structure
- `workingLocation` structure

**Fix:** Already updated User.java

### 4. PG Model Doesn't Match MongoDB Schema

**MongoDB Schema has:**
- `title` (not `name`)
- `location` (not `address`)
- `sharingType`, `bedrooms`, `bathrooms`
- `preferredTenant`
- `status` (available, sold, onRent)
- `rentalPeriod`, `soldDate`, `rentalStartDate`, `rentalEndDate`
- `distanceToCollege`
- `videos` array
- `coordinates` object

**Fix:** Update PG.java model

### 5. Authentication Response Format

**Node.js Login Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "token": "...",
  "user": {
    "id": "...",
    "name": "...",
    "email": "...",
    "role": "...",
    "city": "...",
    "collegeName": "...",
    "collegeLocation": {...},
    "phoneNumber": "..."
  }
}
```

**Fix:** Update AuthController login method

### 6. File Upload Handling

**Node.js:** Uses Multer with Cloudinary
**Spring Boot:** Needs MultipartFile handling with Cloudinary

**Fix:** Update controllers to handle `MultipartFile[]`

## Step-by-Step Fix Plan

1. ✅ Update User model
2. ✅ Update SignupRequest DTO
3. ⏳ Create ApiResponse wrapper
4. ⏳ Fix AuthController to match Node.js response format
5. ⏳ Fix PG model to match MongoDB schema
6. ⏳ Fix all route mappings
7. ⏳ Update all controllers to use ApiResponse
8. ⏳ Fix file upload handling
9. ⏳ Update frontend API base URL
10. ⏳ Test all endpoints

## Next Steps

Continue fixing controllers and models one by one to match Node.js backend exactly.

