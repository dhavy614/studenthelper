# Spring Boot Backend - Critical Fixes Required

## ⚠️ CRITICAL: Route Mappings Must Match Node.js Backend

### Current Issues:
1. **PG Routes:** Spring Boot uses `/api/pgs` but Node.js uses `/api/pg`
2. **Hostel Routes:** Spring Boot uses `/api/hostels` but Node.js uses `/api/hostel`
3. **Item Routes:** Spring Boot uses `/api/items` but Node.js uses `/api/item`
4. **Message Routes:** Spring Boot uses `/api/messages` but Node.js uses `/api/message`

### Fix Required:
Update all `@RequestMapping` in controllers:
- `PGController`: Change from `/api/pgs` to `/api/pg`
- `HostelController`: Change from `/api/hostels` to `/api/hostel`
- `ItemController`: Change from `/api/items` to `/api/item`
- `MessageController`: Change from `/api/messages` to `/api/message`

## Response Format Fix

All controllers must return:
```json
{
  "success": true/false,
  "message": "...",
  "data": {...}
}
```

Use `ApiResponse<T>` wrapper class (already created).

## Files Updated:
1. ✅ User.java - Fixed to match MongoDB schema
2. ✅ SignupRequest.java - Fixed to match Node.js format
3. ✅ AuthController.java - Fixed to match Node.js response format
4. ✅ ApiResponse.java - Created standard response wrapper

## Files Still Need Fixing:
1. ⏳ PGController.java - Fix route mapping and response format
2. ⏳ HostelController.java - Fix route mapping and response format
3. ⏳ ItemController.java - Fix route mapping and response format
4. ⏳ MessageController.java - Fix route mapping and response format
5. ⏳ PG.java model - Update to match MongoDB schema exactly
6. ⏳ Hostel.java model - Update to match MongoDB schema exactly
7. ⏳ Item.java model - Update to match MongoDB schema exactly
8. ⏳ Message.java model - Update to match MongoDB schema exactly

## Frontend Update Required:
Update `frontend/src/utils/constants.js`:
```javascript
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:5000/api'
```

Note: Spring Boot runs on port 5000 by default (check application.properties).

## Next Steps:
1. Fix all route mappings
2. Update all models to match MongoDB schemas
3. Update all controllers to use ApiResponse
4. Test all endpoints
5. Update frontend API base URL

