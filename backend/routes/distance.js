/**
 * Distance Calculation Routes
 */

import express from 'express'
import { calculateDistance, geocode, validateLocation } from '../controllers/distanceController.js'
import auth from '../middleware/auth.js'

const router = express.Router()

// Log route registration
console.log('📏 Distance routes registered:')
console.log('   POST /api/distance/geocode')
console.log('   POST /api/distance/validate-location')
console.log('   POST /api/distance/calculate')

// Geocode endpoint (public)
router.post('/geocode', geocode)  // POST /api/distance/geocode

// Validate location endpoint (public)
router.post('/validate-location', validateLocation)  // POST /api/distance/validate-location

// Protected route (require authentication)
router.post('/calculate', auth, calculateDistance)  // POST /api/distance/calculate

export default router

