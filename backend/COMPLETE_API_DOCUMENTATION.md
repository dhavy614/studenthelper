# Complete API Documentation

## Overview

This document provides complete documentation for all APIs in the Student Helper backend.

## Base URL

```
http://localhost:5000/api
```

## Authentication

Most APIs require authentication using JWT tokens. Include the token in the Authorization header:

```
Authorization: Bearer <your-token>
```

---

## 🔐 Authentication APIs

### POST /api/auth/signup
Create a new user account.

**Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "StrongPass123!",
  "phoneNumber": "1234567890",
  "city": "Nadiad",
  "role": "student",
  "collegeName": "College Name",
  "collegeLocation": {
    "coordinates": {
      "lat": 22.6944,
      "lng": 72.8606
    }
  }
}
```

**Response:**
```json
{
  "success": true,
  "token": "jwt-token",
  "user": { ... }
}
```

### POST /api/auth/login
Login with email and password.

**Body:**
```json
{
  "email": "john@example.com",
  "password": "StrongPass123!"
}
```

**Response:**
```json
{
  "success": true,
  "token": "jwt-token",
  "user": { ... }
}
```

### GET /api/auth/me
Get current authenticated user.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "user": { ... }
}
```

---

## 🏠 PG APIs

### GET /api/pg
Get all PGs with filters.

**Query Params:**
- `city` - Filter by city
- `minPrice`, `maxPrice` - Price range
- `sharingType` - single, double, triple, quad
- `ac`, `furnished`, `ownerOnFirstFloor`, `foodAvailable`, `parking` - true/false
- `minDistance`, `maxDistance` - Distance range (km)
- `search` - Search in title/location
- `collegeLocation` - JSON string for distance calculation

**Response:**
```json
{
  "success": true,
  "count": 10,
  "pgs": [ ... ]
}
```

### GET /api/pg/:id
Get single PG by ID.

**Query Params:**
- `collegeLocation` - JSON string for distance calculation

**Response:**
```json
{
  "success": true,
  "pg": { ... }
}
```

### POST /api/pg
Create new PG (Broker only).

**Headers:** `Authorization: Bearer <token>`

**Body:** FormData with:
- All PG fields
- `images` - Multiple image files
- `videos` - Multiple video files
- `coordinates[lat]`, `coordinates[lng]` - Location coordinates

**Response:**
```json
{
  "success": true,
  "message": "PG created successfully",
  "pg": { ... }
}
```

### PUT /api/pg/:id
Update PG (Broker only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Body:** FormData (same as create)

**Response:**
```json
{
  "success": true,
  "message": "PG updated successfully",
  "pg": { ... }
}
```

### DELETE /api/pg/:id
Delete PG (Broker only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "message": "PG deleted successfully"
}
```

### GET /api/pg/my-pgs
Get PGs created by authenticated broker.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "count": 5,
  "pgs": [ ... ]
}
```

### PATCH /api/pg/:id/status
Update PG status (Broker only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Body:**
```json
{
  "status": "sold",
  "rentalPeriod": 11,
  "soldDate": "2024-01-15T00:00:00.000Z"
}
```

**Status values:** `available`, `onRent`, `sold`

**Response:**
```json
{
  "success": true,
  "message": "PG status updated to sold",
  "pg": { ... }
}
```

---

## 🏫 Hostel APIs

### GET /api/hostel
Get all hostels with filters.

**Query Params:**
- `city` - Filter by city
- `gender` - boys, girls, both
- `minFees`, `maxFees` - Price range
- `facilities` - Comma-separated (mess, wifi, laundry, gym, etc.)
- `status` - active, inactive, full
- `search` - Search in name/location

**Response:**
```json
{
  "success": true,
  "count": 10,
  "hostels": [ ... ]
}
```

### GET /api/hostel/:id
Get single hostel by ID.

**Response:**
```json
{
  "success": true,
  "hostel": { ... }
}
```

### POST /api/hostel
Create new hostel (Hostel Admin only).

**Headers:** `Authorization: Bearer <token>`

**Body:** FormData with:
- All hostel fields
- `images` - Multiple image files
- `videos` - Multiple video files
- `roomType_single`, `roomType_double`, `roomType_triple`, `roomType_quad` - Room type images
- `coordinates[lat]`, `coordinates[lng]` - Location coordinates
- `facilities[mess]`, `facilities[wifi]`, etc. - Facility checkboxes

**Response:**
```json
{
  "success": true,
  "message": "Hostel created successfully",
  "hostel": { ... }
}
```

### PUT /api/hostel/:id
Update hostel (Hostel Admin only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Body:** FormData (same as create)

**Response:**
```json
{
  "success": true,
  "message": "Hostel updated successfully",
  "hostel": { ... }
}
```

### DELETE /api/hostel/:id
Delete hostel (Hostel Admin only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "message": "Hostel deleted successfully"
}
```

### GET /api/hostel/my-hostels
Get hostels created by authenticated admin.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "count": 5,
  "hostels": [ ... ]
}
```

### PATCH /api/hostel/:id/status
Update hostel status (Hostel Admin only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Body:**
```json
{
  "status": "full",
  "availableRooms": 0
}
```

**Status values:** `active`, `inactive`, `full`

**Response:**
```json
{
  "success": true,
  "message": "Hostel status updated to full",
  "hostel": { ... }
}
```

---

## 🛒 Marketplace Item APIs

### GET /api/item
Get all items with filters.

**Query Params:**
- `city` - Filter by city
- `category` - books, electronics, furniture, clothing, other
- `minPrice`, `maxPrice` - Price range
- `condition` - new, like-new, good, fair, poor
- `status` - available, sold, reserved
- `search` - Search in title/description

**Response:**
```json
{
  "success": true,
  "count": 20,
  "items": [ ... ]
}
```

### GET /api/item/:id
Get single item by ID.

**Response:**
```json
{
  "success": true,
  "item": { ... }
}
```

### POST /api/item
Create new item (Student only).

**Headers:** `Authorization: Bearer <token>`

**Body:** FormData with:
- All item fields
- `images` - Multiple image files

**Response:**
```json
{
  "success": true,
  "message": "Item created successfully",
  "item": { ... }
}
```

### PUT /api/item/:id
Update item (Student only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Body:** FormData (same as create)

**Response:**
```json
{
  "success": true,
  "message": "Item updated successfully",
  "item": { ... }
}
```

### DELETE /api/item/:id
Delete item (Student only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "message": "Item deleted successfully"
}
```

### GET /api/item/my-items
Get items posted by authenticated student.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "count": 5,
  "items": [ ... ]
}
```

### PATCH /api/item/:id/status
Update item status (Student only, owner only).

**Headers:** `Authorization: Bearer <token>`

**Body:**
```json
{
  "status": "sold"
}
```

**Status values:** `available`, `sold`, `reserved`

**Response:**
```json
{
  "success": true,
  "message": "Item status updated to sold",
  "item": { ... }
}
```

---

## 💬 Message/Chat APIs

### GET /api/message/conversations
Get all conversations for authenticated user.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "count": 5,
  "conversations": [
    {
      "user": { "id": "...", "name": "...", "email": "..." },
      "lastMessage": "Hello!",
      "lastMessageTime": "2024-01-15T10:00:00.000Z",
      "unreadCount": 2,
      "relatedTo": { "type": "pg", "id": "..." }
    }
  ]
}
```

### GET /api/message/:userId
Get messages between authenticated user and another user.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "count": 10,
  "messages": [ ... ]
}
```

### POST /api/message
Send a message.

**Headers:** `Authorization: Bearer <token>`

**Body:**
```json
{
  "receiverId": "user-id",
  "content": "Hello!",
  "relatedTo": {
    "type": "pg",
    "id": "pg-id"
  }
}
```

**Response:**
```json
{
  "success": true,
  "message": "Message sent successfully",
  "data": { ... }
}
```

### PATCH /api/message/:messageId/read
Mark message as read.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "message": "Message marked as read",
  "data": { ... }
}
```

### GET /api/message/unread-count
Get unread message count.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "unreadCount": 5
}
```

---

## 👤 User Profile APIs

### GET /api/user/profile/me
Get authenticated user's profile.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "success": true,
  "user": { ... }
}
```

### PUT /api/user/profile/me
Update authenticated user's profile.

**Headers:** `Authorization: Bearer <token>`

**Body:**
```json
{
  "name": "Updated Name",
  "phoneNumber": "9876543210",
  "city": "Ahmedabad",
  "collegeName": "New College",
  "collegeLocation": {
    "coordinates": {
      "lat": 23.0225,
      "lng": 72.5714
    }
  }
}
```

**Response:**
```json
{
  "success": true,
  "message": "Profile updated successfully",
  "user": { ... }
}
```

### GET /api/user/:id
Get public user info by ID.

**Response:**
```json
{
  "success": true,
  "user": {
    "id": "...",
    "name": "...",
    "email": "...",
    "role": "...",
    "city": "...",
    "collegeName": "..."
  }
}
```

---

## Error Responses

All APIs return errors in this format:

```json
{
  "success": false,
  "message": "Error message",
  "error": "Detailed error message (in development)"
}
```

**Status Codes:**
- `200` - Success
- `201` - Created
- `400` - Bad Request (validation error)
- `401` - Unauthorized (no/invalid token)
- `403` - Forbidden (not authorized)
- `404` - Not Found
- `500` - Server Error

---

## Notes

1. **File Uploads**: Use `multipart/form-data` for endpoints that accept files
2. **Authentication**: Most endpoints require JWT token in Authorization header
3. **Role-Based Access**: Some endpoints are restricted to specific roles
4. **Distance Calculation**: Include `collegeLocation` in query params for PG APIs to get road distance
5. **Pagination**: Currently not implemented, but can be added if needed
6. **Rate Limiting**: Not implemented, but recommended for production

---

## Testing

Use tools like:
- Postman
- Thunder Client (VS Code extension)
- curl
- Frontend application

Example curl command:
```bash
curl -X GET http://localhost:5000/api/pg?city=Nadiad \
  -H "Authorization: Bearer YOUR_TOKEN"
```

