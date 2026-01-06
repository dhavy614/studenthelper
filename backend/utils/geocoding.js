/**
 * Geocoding Utility
 * 
 * Converts addresses to coordinates using Nominatim (OpenStreetMap)
 * Free, no API key required
 * 
 * Note: Uses native fetch (available in Node.js 18+)
 */

/**
 * Geocode an address to get coordinates
 * 
 * @param {String} address - Full address string
 * @returns {Promise<Object>} - { lat: number, lng: number, display_name: string }
 */
export const geocodeAddress = async (address) => {
  try {
    if (!address || !address.trim()) {
      throw new Error('Address is required')
    }

    // Use Nominatim (OpenStreetMap geocoding service)
    // Free, no API key needed, but has rate limits
    const encodedAddress = encodeURIComponent(address.trim())
    const nominatimUrl = `https://nominatim.openstreetmap.org/search?format=json&q=${encodedAddress}&limit=1`

    console.log(`🌍 Geocoding address: "${address}"`)

    const response = await fetch(nominatimUrl, {
      headers: {
        'User-Agent': 'Student-Helper-App/1.0' // Required by Nominatim
      }
    })

    if (!response.ok) {
      throw new Error(`Geocoding service returned ${response.status}`)
    }

    const data = await response.json()

    if (!data || data.length === 0) {
      throw new Error('Address not found. Please provide a more specific address.')
    }

    const result = data[0]
    const coordinates = {
      lat: parseFloat(result.lat),
      lng: parseFloat(result.lon),
      display_name: result.display_name
    }

    console.log(`✅ Geocoded to: (${coordinates.lat}, ${coordinates.lng}) - ${coordinates.display_name}`)

    return coordinates
  } catch (error) {
    console.error('Error geocoding address:', error)
    throw new Error(`Failed to geocode address: ${error.message}`)
  }
}

/**
 * Reverse geocode coordinates to get address
 * 
 * @param {Number} lat - Latitude
 * @param {Number} lng - Longitude
 * @returns {Promise<String>} - Formatted address string
 */
export const reverseGeocode = async (lat, lng) => {
  try {
    const nominatimUrl = `https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lng}`

    const response = await fetch(nominatimUrl, {
      headers: {
        'User-Agent': 'Student-Helper-App/1.0'
      }
    })

    if (!response.ok) {
      throw new Error(`Reverse geocoding service returned ${response.status}`)
    }

    const data = await response.json()

    if (!data || !data.display_name) {
      throw new Error('Could not reverse geocode coordinates')
    }

    return data.display_name
  } catch (error) {
    console.error('Error reverse geocoding:', error)
    throw new Error(`Failed to reverse geocode: ${error.message}`)
  }
}

