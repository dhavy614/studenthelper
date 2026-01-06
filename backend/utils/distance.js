/**
 * Distance Calculation Utility
 * 
 * Calculates road distance (not direct distance) between two points
 * Uses OSRM (Open Source Routing Machine) - free, no API key required
 * 
 * OSRM provides road network routing, so distance follows actual roads
 * 
 * Note: Uses native fetch (available in Node.js 18+)
 */

/**
 * Calculate road distance between two coordinates
 * 
 * @param {Object} point1 - { lat: number, lng: number }
 * @param {Object} point2 - { lat: number, lng: number }
 * @returns {Promise<Object>} - { distance: number (in km), duration: number (in minutes) }
 */
export const calculateRoadDistance = async (point1, point2) => {
  try {
    // Validate inputs
    if (!point1 || !point2) {
      throw new Error('Both points are required')
    }

    if (!point1.lat || !point1.lng || !point2.lat || !point2.lng) {
      throw new Error('Both points must have lat and lng')
    }

    // OSRM API endpoint (public, free, no API key needed)
    // Format: /route/v1/driving/{lng1},{lat1};{lng2},{lat2}
    // Note: OSRM uses [lng, lat] order (not lat, lng)
    const osrmUrl = `http://router.project-osrm.org/route/v1/driving/${point1.lng},${point1.lat};${point2.lng},${point2.lat}?overview=false&alternatives=false&steps=false`

    console.log(`🗺️  Calculating road distance from (${point1.lat}, ${point1.lng}) to (${point2.lat}, ${point2.lng})`)

    const response = await fetch(osrmUrl)
    const data = await response.json()

    if (data.code !== 'Ok' || !data.routes || data.routes.length === 0) {
      // If OSRM fails, fall back to Haversine formula (direct distance)
      console.warn('⚠️  OSRM routing failed, using direct distance')
      return calculateDirectDistance(point1, point2)
    }

    // Extract distance and duration from OSRM response
    const route = data.routes[0]
    const distanceInMeters = route.distance // Distance in meters
    const durationInSeconds = route.duration // Duration in seconds

    // Convert to kilometers and minutes
    const distanceInKm = (distanceInMeters / 1000).toFixed(2)
    const durationInMinutes = Math.round(durationInSeconds / 60)

    console.log(`✅ Road distance: ${distanceInKm} km, Duration: ${durationInMinutes} minutes`)

    return {
      distance: parseFloat(distanceInKm),
      duration: durationInMinutes,
      method: 'road' // Indicates this is road distance
    }
  } catch (error) {
    console.error('Error calculating road distance:', error)
    // Fall back to direct distance if road calculation fails
    return calculateDirectDistance(point1, point2)
  }
}

/**
 * Calculate direct distance (Haversine formula) - fallback method
 * This calculates straight-line distance, not road distance
 * 
 * @param {Object} point1 - { lat: number, lng: number }
 * @param {Object} point2 - { lat: number, lng: number }
 * @returns {Object} - { distance: number (in km), method: 'direct' }
 */
export const calculateDirectDistance = (point1, point2) => {
  // Haversine formula to calculate distance between two points on Earth
  const R = 6371 // Earth's radius in kilometers
  const dLat = (point2.lat - point1.lat) * (Math.PI / 180)
  const dLng = (point2.lng - point1.lng) * (Math.PI / 180)
  
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(point1.lat * (Math.PI / 180)) *
      Math.cos(point2.lat * (Math.PI / 180)) *
      Math.sin(dLng / 2) *
      Math.sin(dLng / 2)
  
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  const distance = R * c

  console.log(`📏 Direct distance: ${distance.toFixed(2)} km`)

  return {
    distance: parseFloat(distance.toFixed(2)),
    method: 'direct' // Indicates this is direct distance
  }
}

/**
 * Calculate distance for multiple PGs from a college location
 * 
 * @param {Object} collegeLocation - { lat: number, lng: number }
 * @param {Array} pgLocations - [{ _id: string, coordinates: { lat, lng } }, ...]
 * @returns {Promise<Array>} - Array of PGs with distance added
 */
export const calculateDistancesForPGs = async (collegeLocation, pgLocations) => {
  if (!collegeLocation || !collegeLocation.lat || !collegeLocation.lng) {
    console.warn('⚠️  College location not available, skipping distance calculation')
    return pgLocations.map(pg => ({
      ...pg,
      distanceToCollege: 0,
      distanceMethod: 'unknown'
    }))
  }

  try {
    // Calculate distances for all PGs
    const pgsWithDistance = await Promise.all(
      pgLocations.map(async (pg) => {
        if (!pg.coordinates || !pg.coordinates.lat || !pg.coordinates.lng) {
          return {
            ...pg,
            distanceToCollege: 0,
            distanceMethod: 'unknown'
          }
        }

        const distanceResult = await calculateRoadDistance(
          collegeLocation,
          pg.coordinates
        )

        return {
          ...pg,
          distanceToCollege: distanceResult.distance,
          distanceMethod: distanceResult.method,
          estimatedTravelTime: distanceResult.duration || null
        }
      })
    )

    return pgsWithDistance
  } catch (error) {
    console.error('Error calculating distances for PGs:', error)
    return pgLocations.map(pg => ({
      ...pg,
      distanceToCollege: 0,
      distanceMethod: 'error'
    }))
  }
}

