# Map & Distance Calculation Setup

## What's Implemented

### 1. **OpenStreetMap + Leaflet.js**
- ✅ Already installed and configured
- ✅ MapComponent uses OpenStreetMap tiles
- ✅ Interactive maps for location selection
- ✅ Custom markers (blue for PG, red for college)

### 2. **College Location**
- ✅ Students mark college location on map during signup
- ✅ Location stored in user profile
- ✅ Required for students

### 3. **PG Location**
- ✅ Brokers mark PG location when creating PG
- ✅ Location stored in PG document
- ✅ Required for all PGs

### 4. **Road Distance Calculation**
- ✅ Uses OSRM (Open Source Routing Machine)
- ✅ Free, no API key required
- ✅ Calculates actual road distance (not direct)
- ✅ Includes estimated travel time
- ✅ Falls back to direct distance if OSRM fails

## How It Works

### Student Signup Flow:
1. Student enters college name
2. Student clicks on map to mark college location
3. Location saved to user profile
4. Used for distance calculation later

### Broker Creates PG:
1. Broker fills PG details
2. Broker clicks on map to mark PG location
3. Location saved with PG
4. Used for distance calculation

### Student Views PGs:
1. Student's college location sent with API request
2. Backend calculates road distance for each PG
3. Distance displayed in PG list and details
4. Map shows both PG and college locations

## Distance Calculation

### OSRM (Open Source Routing Machine)
- **Service**: `http://router.project-osrm.org`
- **Free**: No API key needed
- **Method**: Road network routing
- **Returns**: Distance (km) and duration (minutes)

### Fallback
If OSRM fails:
- Uses Haversine formula (direct distance)
- Still provides distance, but not road distance

## API Usage

### Get PGs with Distance:
```
GET /api/pg?city=Nadiad&collegeLocation={"lat":22.6944,"lng":72.8606}
```

### Get Single PG with Distance:
```
GET /api/pg/:id?collegeLocation={"lat":22.6944,"lng":72.8606}
```

## Frontend Integration

### Signup Page:
- Map for college location selection
- Required for students
- Validates location is selected

### PG List:
- Automatically sends college location
- Shows distance in PG cards
- Filters by distance

### PG Details:
- Shows distance prominently
- Map with both locations
- Estimated travel time

## Testing

1. **Signup as Student:**
   - Enter college name
   - Click map to mark location
   - Verify location is saved

2. **Create PG as Broker:**
   - Fill form
   - Click map to mark PG location
   - Verify location is saved

3. **View PGs as Student:**
   - Check distance is calculated
   - Verify map shows both locations
   - Check distance accuracy

## Notes

- OSRM is free but has rate limits
- For production, consider self-hosting OSRM
- Distance calculation happens on-demand (not stored)
- Can be cached for better performance

## Troubleshooting

### Distance not calculating:
- Check college location is set in user profile
- Check PG has coordinates
- Check backend logs for OSRM errors
- Verify network connectivity

### Map not showing:
- Check Leaflet CSS is imported
- Check map container has height
- Check coordinates are valid

### Distance seems wrong:
- OSRM uses road network (may differ from Google Maps)
- Check coordinates are correct
- Verify both locations are in same area

