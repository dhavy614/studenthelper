/**
 * Distance Calculation Controller
 * 
 * Handles distance calculation requests with address geocoding
 */

import { geocodeAddress } from '../utils/geocoding.js'
import { calculateRoadDistance } from '../utils/distance.js'

/**
 * Geocode an address to coordinates
 * 
 * POST /api/distance/geocode
 * Body: { address: string, city?: string }
 */
export const geocode = async (req, res) => {
  try {
    const { address, city } = req.body
    if (!address) {
      return res.status(400).json({ success: false, message: 'Address is required' })
    }

    const coordinates = await geocodeAddress(address, city)

    if (coordinates) {
      res.json({ success: true, data: coordinates })
    } else {
      res.status(404).json({ success: false, message: 'Could not find coordinates for the given address' })
    }
  } catch (error) {
    console.error('Error geocoding address:', error)
    res.status(500).json({ success: false, message: 'Server error during geocoding', error: error.message })
  }
}

/**
 * Validate if a location is valid (not in water, etc.)
 * 
 * POST /api/distance/validate-location
 * Body: { lat: number, lng: number }
 */
export const validateLocation = async (req, res) => {
  try {
    const { lat, lng } = req.body

    if (lat == null || lng == null || isNaN(lat) || isNaN(lng)) {
      return res.status(400).json({
        success: false,
        valid: false,
        message: 'Invalid coordinates provided'
      })
    }

    // Basic coordinate validation
    if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
      return res.json({
        success: true,
        valid: false,
        message: 'Coordinates are outside valid range'
      })
    }

    // Use reverse geocoding to check if location is valid
    try {
      const { reverseGeocode } = await import('../utils/geocoding.js')
      const address = await reverseGeocode(lat, lng)
      
      if (!address) {
        return res.json({
          success: true,
          valid: false,
          message: 'Location appears to be invalid or in water'
        })
      }

      // Check if address contains water-related terms
      const waterTerms = ['ocean', 'sea', 'water', 'lake', 'river', 'bay', 'gulf', 'strait']
      const addressLower = address.toLowerCase()
      const isWater = waterTerms.some(term => addressLower.includes(term))

      if (isWater) {
        return res.json({
          success: true,
          valid: false,
          message: 'This location appears to be in water. Please select a location on land.'
        })
      }

      return res.json({
        success: true,
        valid: true,
        message: 'Location is valid',
        address: address
      })
    } catch (error) {
      // If reverse geocoding fails, assume location might be valid but warn
      console.warn('Reverse geocoding failed for validation:', error)
      return res.json({
        success: true,
        valid: true, // Default to valid if we can't verify
        message: 'Location validation completed'
      })
    }
  } catch (error) {
    console.error('Error validating location:', error)
    res.status(500).json({
      success: false,
      valid: false,
      message: 'Error validating location',
      error: error.message
    })
  }
}

/**
 * Calculate distance between two coordinates
 * 
 * POST /api/distance/calculate
 * Body: { 
 *   originCoordinates: { lat: number, lng: number } (required),
 *   destinationCoordinates: { lat: number, lng: number } (required),
 *   OR address: string (optional, will geocode if coordinates not provided)
 * }
 */
export const calculateDistance = async (req, res) => {
  try {
    const { originCoordinates, destinationCoordinates, address } = req.body

    // Validate destination coordinates (PG location)
    if (!destinationCoordinates || !destinationCoordinates.lat || !destinationCoordinates.lng) {
      return res.status(400).json({
        success: false,
        message: 'Destination coordinates are required'
      })
    }

    // Get origin coordinates (student's location)
    let sourceCoordinates = null

    // If origin coordinates are provided directly, use them
    if (originCoordinates && originCoordinates.lat && originCoordinates.lng) {
      sourceCoordinates = {
        lat: parseFloat(originCoordinates.lat),
        lng: parseFloat(originCoordinates.lng)
      }
    } 
    // Otherwise, if address is provided, geocode it
    else if (address && address.trim()) {
      try {
        const geocoded = await geocodeAddress(address)
        sourceCoordinates = {
          lat: geocoded.lat,
          lng: geocoded.lng
        }
      } catch (error) {
        return res.status(400).json({
          success: false,
          message: error.message || 'Failed to geocode address'
        })
      }
    } else {
      return res.status(400).json({
        success: false,
        message: 'Either originCoordinates or address must be provided'
      })
    }

    // Parse destination coordinates
    const targetCoordinates = {
      lat: parseFloat(destinationCoordinates.lat),
      lng: parseFloat(destinationCoordinates.lng)
    }

    // Calculate road distance
    const distanceResult = await calculateRoadDistance(sourceCoordinates, targetCoordinates)

    res.json({
      success: true,
      data: {
        distance: distanceResult.distance,
        duration: distanceResult.duration,
        method: distanceResult.method
      },
      source: {
        coordinates: sourceCoordinates,
        address: address || null
      },
      destination: {
        coordinates: targetCoordinates
      }
    })
  } catch (error) {
    console.error('Error calculating distance:', error)
    res.status(500).json({
      success: false,
      message: 'Error calculating distance',
      error: error.message
    })
  }
}

